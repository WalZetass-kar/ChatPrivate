import { mutation, query } from "./_generated/server";
import { v } from "convex/values";

export const getConversation = query({
  args: {
    conversationId: v.string(),
    userId: v.string(),
  },
  handler: async (ctx, args) => {
    const conv = await ctx.db
      .query("conversations")
      .withIndex("by_conversationId", (q) => q.eq("conversationId", args.conversationId))
      .first();

    if (!conv) return null;
    if (conv.user1Id !== args.userId && conv.user2Id !== args.userId) {
      throw new Error("Unauthorized: Akses ditolak");
    }

    const partnerId = conv.user1Id === args.userId ? conv.user2Id : conv.user1Id;
    const partner = await ctx.db
      .query("users")
      .withIndex("by_userId", (q) => q.eq("userId", partnerId))
      .first();

    return {
      ...conv,
      partner,
    };
  },
});

export const updateDisappearingMessages = mutation({
  args: {
    conversationId: v.string(),
    userId: v.string(),
    hours: v.number(),
  },
  handler: async (ctx, args) => {
    const conv = await ctx.db
      .query("conversations")
      .withIndex("by_conversationId", (q) => q.eq("conversationId", args.conversationId))
      .first();

    if (!conv) throw new Error("Conversation tidak ditemukan");
    if (conv.user1Id !== args.userId && conv.user2Id !== args.userId) {
      throw new Error("Unauthorized");
    }

    await ctx.db.patch(conv._id, {
      disappearingHours: args.hours,
    });

    return { success: true };
  },
});
