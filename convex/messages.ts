import { mutation, query } from "./_generated/server";
import { v } from "convex/values";

export const sendMessage = mutation({
  args: {
    messageId: v.string(), // Client-generated idempotency key
    conversationId: v.string(),
    senderId: v.string(),
    ciphertext: v.string(), // E2EE encrypted by sender
    nonce: v.string(),      // Authenticated encryption nonce/IV
    messageType: v.string(), // TEXT, IMAGE, AUDIO, DOCUMENT
    replyToMessageId: v.optional(v.string()),
    attachmentUrl: v.optional(v.string()),
    audioDuration: v.optional(v.string()),
  },
  handler: async (ctx, args) => {
    // 1. Authorization check: sender must belong to conversation
    const conversation = await ctx.db
      .query("conversations")
      .withIndex("by_conversationId", (q) => q.eq("conversationId", args.conversationId))
      .first();

    if (!conversation) throw new Error("Conversation tidak ditemukan");
    if (conversation.user1Id !== args.senderId && conversation.user2Id !== args.senderId) {
      throw new Error("Unauthorized: Kamu bukan anggota percakapan ini");
    }

    // 2. Idempotency check: prevent duplicate sends
    const existing = await ctx.db
      .query("messages")
      .withIndex("by_messageId", (q) => q.eq("messageId", args.messageId))
      .first();

    if (existing) return existing;

    const now = Date.now();
    const expiresAt = conversation.disappearingHours > 0
      ? now + conversation.disappearingHours * 60 * 60 * 1000
      : undefined;

    const newMessage = {
      messageId: args.messageId,
      conversationId: args.conversationId,
      senderId: args.senderId,
      ciphertext: args.ciphertext,
      nonce: args.nonce,
      messageType: args.messageType,
      replyToMessageId: args.replyToMessageId,
      attachmentUrl: args.attachmentUrl,
      audioDuration: args.audioDuration,
      status: "sent",
      createdAt: now,
      expiresAt,
    };

    await ctx.db.insert("messages", newMessage);

    // Update conversation last message timestamp
    await ctx.db.patch(conversation._id, {
      lastMessageId: args.messageId,
      lastMessageTime: now,
    });

    return newMessage;
  },
});

export const getMessages = query({
  args: {
    conversationId: v.string(),
    userId: v.string(),
  },
  handler: async (ctx, args) => {
    // Authorization check
    const conversation = await ctx.db
      .query("conversations")
      .withIndex("by_conversationId", (q) => q.eq("conversationId", args.conversationId))
      .first();

    if (!conversation) return [];
    if (conversation.user1Id !== args.userId && conversation.user2Id !== args.userId) {
      throw new Error("Unauthorized: Akses ditolak");
    }

    const now = Date.now();
    const messages = await ctx.db
      .query("messages")
      .withIndex("by_conversationId", (q) => q.eq("conversationId", args.conversationId))
      .order("asc")
      .collect();

    // Filter out soft-deleted and expired messages
    return messages.filter((m) => {
      if (m.deletedAt) return false;
      if (m.expiresAt && now > m.expiresAt) return false;
      return true;
    });
  },
});

export const markAsRead = mutation({
  args: {
    conversationId: v.string(),
    readerUserId: v.string(),
  },
  handler: async (ctx, args) => {
    const unreadMessages = await ctx.db
      .query("messages")
      .withIndex("by_conversationId", (q) => q.eq("conversationId", args.conversationId))
      .filter((q) => q.and(
        q.neq(q.field("senderId"), args.readerUserId),
        q.neq(q.field("status"), "read")
      ))
      .collect();

    const now = Date.now();
    for (const msg of unreadMessages) {
      await ctx.db.patch(msg._id, {
        status: "read",
        readAt: now,
      });
    }

    return { count: unreadMessages.length };
  },
});

export const editMessage = mutation({
  args: {
    messageId: v.string(),
    senderId: v.string(),
    newCiphertext: v.string(),
    newNonce: v.string(),
  },
  handler: async (ctx, args) => {
    const message = await ctx.db
      .query("messages")
      .withIndex("by_messageId", (q) => q.eq("messageId", args.messageId))
      .first();

    if (!message) throw new Error("Pesan tidak ditemukan");
    if (message.senderId !== args.senderId) {
      throw new Error("Unauthorized: Hanya pengirim yang dapat mengedit pesan");
    }

    await ctx.db.patch(message._id, {
      ciphertext: args.newCiphertext,
      nonce: args.newNonce,
      editedAt: Date.now(),
    });

    return { success: true };
  },
});

export const deleteMessage = mutation({
  args: {
    messageId: v.string(),
    userId: v.string(),
  },
  handler: async (ctx, args) => {
    const message = await ctx.db
      .query("messages")
      .withIndex("by_messageId", (q) => q.eq("messageId", args.messageId))
      .first();

    if (!message) throw new Error("Pesan tidak ditemukan");
    if (message.senderId !== args.userId) {
      throw new Error("Unauthorized: Hanya pengirim yang dapat menghapus pesan");
    }

    await ctx.db.patch(message._id, {
      deletedAt: Date.now(),
    });

    return { success: true };
  },
});

export const setTypingIndicator = mutation({
  args: {
    conversationId: v.string(),
    userId: v.string(),
    isTyping: v.boolean(),
  },
  handler: async (ctx, args) => {
    const member = await ctx.db
      .query("conversationMembers")
      .withIndex("by_conversation_user", (q) =>
        q.eq("conversationId", args.conversationId).eq("userId", args.userId)
      )
      .first();

    if (member) {
      await ctx.db.patch(member._id, {
        isTyping: args.isTyping,
        lastActiveAt: Date.now(),
      });
    }
  },
});

export const getPartnerTyping = query({
  args: {
    conversationId: v.string(),
    currentUserId: v.string(),
  },
  handler: async (ctx, args) => {
    const partnerMember = await ctx.db
      .query("conversationMembers")
      .withIndex("by_conversationId", (q) => q.eq("conversationId", args.conversationId))
      .filter((q) => q.neq(q.field("userId"), args.currentUserId))
      .first();

    return partnerMember?.isTyping ?? false;
  },
});
