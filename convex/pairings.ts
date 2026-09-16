import { mutation, query } from "./_generated/server";
import { v } from "convex/values";

function generateSecureCode(): string {
  const chars = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ"; // Exclude ambiguous 0/O, 1/I
  let code = "DUO-";
  for (let i = 0; i < 4; i++) {
    code += chars.charAt(Math.floor(Math.random() * chars.length));
  }
  return code;
}

export const createPairingCode = mutation({
  args: { userId: v.string() },
  handler: async (ctx, args) => {
    // Check if user is already paired
    const user = await ctx.db
      .query("users")
      .withIndex("by_userId", (q) => q.eq("userId", args.userId))
      .first();

    if (!user) throw new Error("User tidak ditemukan");
    if (user.partnerId) throw new Error("Akun kamu sudah terhubung dengan satu pasangan aktif.");

    // Expire any previous pending pairings created by this user
    const prevPairings = await ctx.db
      .query("pairings")
      .withIndex("by_creatorUserId", (q) => q.eq("creatorUserId", args.userId))
      .filter((q) => q.eq(q.field("status"), "active"))
      .collect();

    for (const p of prevPairings) {
      await ctx.db.patch(p._id, { status: "cancelled" });
    }

    const code = generateSecureCode();
    const now = Date.now();
    const pairingId = "pair_" + Math.random().toString(36).substring(2, 10);

    const newPairing = {
      pairingId,
      code,
      creatorUserId: args.userId,
      status: "active",
      expiresAt: now + 24 * 60 * 60 * 1000, // 24 hours validity
      createdAt: now,
    };

    await ctx.db.insert("pairings", newPairing);
    return newPairing;
  },
});

export const enterPairingCode = mutation({
  args: {
    userId: v.string(),
    code: v.string(),
  },
  handler: async (ctx, args) => {
    const formattedCode = args.code.trim().toUpperCase();

    // 1. Verify user entering the code
    const enteringUser = await ctx.db
      .query("users")
      .withIndex("by_userId", (q) => q.eq("userId", args.userId))
      .first();

    if (!enteringUser) {
      return { status: "ERROR", message: "User tidak ditemukan." };
    }

    if (enteringUser.partnerId) {
      return { status: "ALREADY_PAIRED", message: "Kamu sudah memiliki pasangan aktif." };
    }

    // 2. Lookup pairing code
    const pairing = await ctx.db
      .query("pairings")
      .withIndex("by_code", (q) => q.eq("code", formattedCode))
      .first();

    if (!pairing || pairing.status !== "active") {
      return { status: "INVALID_CODE", message: "Kode pairing tidak valid atau sudah digunakan." };
    }

    if (pairing.creatorUserId === args.userId) {
      return { status: "ERROR", message: "Kamu tidak bisa menghubungkan akun dengan kode milikmu sendiri." };
    }

    if (Date.now() > pairing.expiresAt) {
      await ctx.db.patch(pairing._id, { status: "expired" });
      return { status: "EXPIRED", message: "Kode pairing sudah kadaluarsa. Minta pasangan buat kode baru." };
    }

    // 3. Verify creator user
    const creatorUser = await ctx.db
      .query("users")
      .withIndex("by_userId", (q) => q.eq("userId", pairing.creatorUserId))
      .first();

    if (!creatorUser || creatorUser.partnerId) {
      return { status: "ALREADY_PAIRED", message: "Pembuat kode ini sudah terhubung dengan pasangan lain." };
    }

    // 4. Create dedicated conversation
    const conversationId = "conv_" + Math.random().toString(36).substring(2, 10);
    const now = Date.now();

    await ctx.db.insert("conversations", {
      conversationId,
      user1Id: creatorUser.userId,
      user2Id: enteringUser.userId,
      pairedAt: now,
      disappearingHours: 0,
      createdAt: now,
    });

    // Conversation members
    await ctx.db.insert("conversationMembers", {
      conversationId,
      userId: creatorUser.userId,
      isTyping: false,
      lastActiveAt: now,
    });
    await ctx.db.insert("conversationMembers", {
      conversationId,
      userId: enteringUser.userId,
      isTyping: false,
      lastActiveAt: now,
    });

    // 5. Link both users to each other
    await ctx.db.patch(creatorUser._id, {
      partnerId: enteringUser.userId,
      conversationId,
      updatedAt: now,
    });
    await ctx.db.patch(enteringUser._id, {
      partnerId: creatorUser.userId,
      conversationId,
      updatedAt: now,
    });

    // 6. Invalidate pairing code
    await ctx.db.patch(pairing._id, {
      status: "paired",
      partnerUserId: enteringUser.userId,
    });

    return {
      status: "SUCCESS",
      conversationId,
      partner: {
        userId: creatorUser.userId,
        name: creatorUser.name,
        displayName: creatorUser.displayName,
        avatarUrl: creatorUser.avatarUrl,
        status: creatorUser.status,
      },
    };
  },
});

export const unpair = mutation({
  args: { userId: v.string() },
  handler: async (ctx, args) => {
    const user = await ctx.db
      .query("users")
      .withIndex("by_userId", (q) => q.eq("userId", args.userId))
      .first();

    if (!user || !user.partnerId) return { success: true };

    const partner = await ctx.db
      .query("users")
      .withIndex("by_userId", (q) => q.eq("userId", user.partnerId))
      .first();

    const now = Date.now();

    // Clear pairing on both users
    await ctx.db.patch(user._id, {
      partnerId: undefined,
      conversationId: undefined,
      updatedAt: now,
    });

    if (partner) {
      await ctx.db.patch(partner._id, {
        partnerId: undefined,
        conversationId: undefined,
        updatedAt: now,
      });
    }

    return { success: true };
  },
});
