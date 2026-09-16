import { defineSchema, defineTable } from "convex/server";
import { v } from "convex/values";

export default defineSchema({
  users: defineTable({
    userId: v.string(),
    authId: v.string(),
    name: v.string(),
    email: v.string(),
    avatarUrl: v.optional(v.string()),
    displayName: v.string(),
    status: v.string(),
    lastSeen: v.number(),
    isOnline: v.boolean(),
    partnerId: v.optional(v.string()),
    conversationId: v.optional(v.string()),
    createdAt: v.number(),
    updatedAt: v.number(),
  })
    .index("by_userId", ["userId"])
    .index("by_authId", ["authId"])
    .index("by_email", ["email"])
    .index("by_partnerId", ["partnerId"]),

  pairings: defineTable({
    pairingId: v.string(),
    code: v.string(), // e.g. "DUO-7842" or "7K3D-9F2B"
    creatorUserId: v.string(),
    partnerUserId: v.optional(v.string()),
    status: v.string(), // "active", "paired", "expired", "cancelled"
    expiresAt: v.number(),
    createdAt: v.number(),
  })
    .index("by_code", ["code"])
    .index("by_creatorUserId", ["creatorUserId"])
    .index("by_status", ["status"]),

  conversations: defineTable({
    conversationId: v.string(),
    user1Id: v.string(),
    user2Id: v.string(),
    pairedAt: v.number(),
    lastMessageId: v.optional(v.string()),
    lastMessageTime: v.optional(v.number()),
    disappearingHours: v.number(), // 0 = off, 24 = 24h, 168 = 7 days
    createdAt: v.number(),
  })
    .index("by_conversationId", ["conversationId"])
    .index("by_user1Id", ["user1Id"])
    .index("by_user2Id", ["user2Id"]),

  conversationMembers: defineTable({
    conversationId: v.string(),
    userId: v.string(),
    isTyping: v.boolean(),
    lastActiveAt: v.number(),
  })
    .index("by_conversationId", ["conversationId"])
    .index("by_userId", ["userId"])
    .index("by_conversation_user", ["conversationId", "userId"]),

  messages: defineTable({
    messageId: v.string(),
    conversationId: v.string(),
    senderId: v.string(),
    ciphertext: v.string(), // E2EE encrypted client-side
    nonce: v.string(),      // Authenticated encryption IV
    messageType: v.string(), // "TEXT", "IMAGE", "AUDIO", "DOCUMENT", "LOCATION"
    replyToMessageId: v.optional(v.string()),
    attachmentUrl: v.optional(v.string()),
    audioDuration: v.optional(v.string()),
    status: v.string(),     // "sent", "delivered", "read"
    createdAt: v.number(),
    editedAt: v.optional(v.number()),
    deletedAt: v.optional(v.number()),
    readAt: v.optional(v.number()),
    expiresAt: v.optional(v.number()),
  })
    .index("by_conversationId", ["conversationId", "createdAt"])
    .index("by_messageId", ["messageId"])
    .index("by_senderId", ["senderId"]),

  messageAttachments: defineTable({
    attachmentId: v.string(),
    messageId: v.string(),
    encryptedFileUrl: v.string(),
    fileType: v.string(),
    fileSize: v.number(),
    thumbnailUrl: v.optional(v.string()),
    createdAt: v.number(),
  })
    .index("by_messageId", ["messageId"]),

  devices: defineTable({
    deviceId: v.string(),
    userId: v.string(),
    pushToken: v.optional(v.string()),
    publicKey: v.optional(v.string()),
    lastActiveAt: v.number(),
  })
    .index("by_deviceId", ["deviceId"])
    .index("by_userId", ["userId"]),

  settings: defineTable({
    userId: v.string(),
    notificationEnabled: v.boolean(),
    readReceiptEnabled: v.boolean(),
    typingIndicatorEnabled: v.boolean(),
    lastSeenVisibility: v.boolean(),
    stealthModeEnabled: v.boolean(),
    ghostNotificationEnabled: v.boolean(),
    autoScrambleMetadata: v.boolean(),
    disappearingHours: v.number(),
    updatedAt: v.number(),
  })
    .index("by_userId", ["userId"]),
});
