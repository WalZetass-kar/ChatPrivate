import { mutation, query } from "./_generated/server";
import { v } from "convex/values";

export const getOrCreateUser = mutation({
  args: {
    authId: v.string(),
    name: v.string(),
    email: v.string(),
    avatarUrl: v.optional(v.string()),
  },
  handler: async (ctx, args) => {
    // Check if user exists by authId or email
    const existing = await ctx.db
      .query("users")
      .withIndex("by_email", (q) => q.eq("email", args.email))
      .first();

    const now = Date.now();

    if (existing) {
      await ctx.db.patch(existing._id, {
        name: args.name,
        avatarUrl: args.avatarUrl ?? existing.avatarUrl,
        lastSeen: now,
        isOnline: true,
        updatedAt: now,
      });
      return existing;
    }

    const userId = "usr_" + Math.random().toString(36).substring(2, 10);
    const newUser = {
      userId,
      authId: args.authId,
      name: args.name,
      email: args.email,
      avatarUrl: args.avatarUrl,
      displayName: args.name,
      status: "Lagi santai ✨",
      lastSeen: now,
      isOnline: true,
      createdAt: now,
      updatedAt: now,
    };

    await ctx.db.insert("users", newUser);

    // Default settings
    await ctx.db.insert("settings", {
      userId,
      notificationEnabled: true,
      readReceiptEnabled: true,
      typingIndicatorEnabled: true,
      lastSeenVisibility: true,
      stealthModeEnabled: false,
      ghostNotificationEnabled: false,
      autoScrambleMetadata: true,
      disappearingHours: 0,
      updatedAt: now,
    });

    return newUser;
  },
});

export const getUserById = query({
  args: { userId: v.string() },
  handler: async (ctx, args) => {
    return await ctx.db
      .query("users")
      .withIndex("by_userId", (q) => q.eq("userId", args.userId))
      .first();
  },
});

export const updateUserProfile = mutation({
  args: {
    userId: v.string(),
    displayName: v.string(),
    status: v.string(),
    avatarUrl: v.optional(v.string()),
  },
  handler: async (ctx, args) => {
    const user = await ctx.db
      .query("users")
      .withIndex("by_userId", (q) => q.eq("userId", args.userId))
      .first();

    if (!user) throw new Error("User tidak ditemukan");

    const now = Date.now();
    await ctx.db.patch(user._id, {
      displayName: args.displayName,
      status: args.status,
      avatarUrl: args.avatarUrl ?? user.avatarUrl,
      updatedAt: now,
    });

    return { success: true };
  },
});

export const updatePresence = mutation({
  args: {
    userId: v.string(),
    isOnline: v.boolean(),
  },
  handler: async (ctx, args) => {
    const user = await ctx.db
      .query("users")
      .withIndex("by_userId", (q) => q.eq("userId", args.userId))
      .first();

    if (user) {
      await ctx.db.patch(user._id, {
        isOnline: args.isOnline,
        lastSeen: Date.now(),
        updatedAt: Date.now(),
      });
    }
  },
});
