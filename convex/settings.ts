import { mutation, query } from "./_generated/server";
import { v } from "convex/values";

export const getSettings = query({
  args: { userId: v.string() },
  handler: async (ctx, args) => {
    return await ctx.db
      .query("settings")
      .withIndex("by_userId", (q) => q.eq("userId", args.userId))
      .first();
  },
});

export const updateSettings = mutation({
  args: {
    userId: v.string(),
    notificationEnabled: v.optional(v.boolean()),
    readReceiptEnabled: v.optional(v.boolean()),
    typingIndicatorEnabled: v.optional(v.boolean()),
    lastSeenVisibility: v.optional(v.boolean()),
    stealthModeEnabled: v.optional(v.boolean()),
    ghostNotificationEnabled: v.optional(v.boolean()),
    autoScrambleMetadata: v.optional(v.boolean()),
    disappearingHours: v.optional(v.number()),
  },
  handler: async (ctx, args) => {
    const existing = await ctx.db
      .query("settings")
      .withIndex("by_userId", (q) => q.eq("userId", args.userId))
      .first();

    const now = Date.now();
    const patchData: Record<string, unknown> = { updatedAt: now };

    if (args.notificationEnabled !== undefined) patchData.notificationEnabled = args.notificationEnabled;
    if (args.readReceiptEnabled !== undefined) patchData.readReceiptEnabled = args.readReceiptEnabled;
    if (args.typingIndicatorEnabled !== undefined) patchData.typingIndicatorEnabled = args.typingIndicatorEnabled;
    if (args.lastSeenVisibility !== undefined) patchData.lastSeenVisibility = args.lastSeenVisibility;
    if (args.stealthModeEnabled !== undefined) patchData.stealthModeEnabled = args.stealthModeEnabled;
    if (args.ghostNotificationEnabled !== undefined) patchData.ghostNotificationEnabled = args.ghostNotificationEnabled;
    if (args.autoScrambleMetadata !== undefined) patchData.autoScrambleMetadata = args.autoScrambleMetadata;
    if (args.disappearingHours !== undefined) patchData.disappearingHours = args.disappearingHours;

    if (existing) {
      await ctx.db.patch(existing._id, patchData);
    } else {
      await ctx.db.insert("settings", {
        userId: args.userId,
        notificationEnabled: args.notificationEnabled ?? true,
        readReceiptEnabled: args.readReceiptEnabled ?? true,
        typingIndicatorEnabled: args.typingIndicatorEnabled ?? true,
        lastSeenVisibility: args.lastSeenVisibility ?? true,
        stealthModeEnabled: args.stealthModeEnabled ?? false,
        ghostNotificationEnabled: args.ghostNotificationEnabled ?? false,
        autoScrambleMetadata: args.autoScrambleMetadata ?? true,
        disappearingHours: args.disappearingHours ?? 0,
        updatedAt: now,
      });
    }

    return { success: true };
  },
});
