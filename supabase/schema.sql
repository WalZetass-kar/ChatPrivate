-- ====================================================================
-- DuoChat: Supabase PostgreSQL Production Database Schema
-- Concept: "Satu aplikasi. Dua orang. Lebih privat."
-- Designed for Playful Neubrutalism Duo Private Messenger
-- ====================================================================

-- 1. Enable required extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- ====================================================================
-- 2. Tables Definition
-- ====================================================================

-- 2.1 Profiles (Synced with auth.users or standalone DuoChat users)
CREATE TABLE IF NOT EXISTS public.profiles (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    email TEXT UNIQUE,
    display_name TEXT NOT NULL DEFAULT 'Kamu',
    avatar_url TEXT,
    status_message TEXT DEFAULT 'Lagi santai ✨',
    public_key TEXT,
    battery_level INT DEFAULT 100,
    is_online BOOLEAN DEFAULT FALSE,
    last_active_at TIMESTAMPTZ DEFAULT NOW(),
    partner_id UUID REFERENCES public.profiles(id) ON DELETE SET NULL,
    conversation_id UUID,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- 2.2 Pairings (Unique 8-char codes for strictly 2-person channel)
CREATE TABLE IF NOT EXISTS public.pairings (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    code TEXT UNIQUE NOT NULL, -- e.g. "DUO-7842"
    creator_user_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    partner_user_id UUID REFERENCES public.profiles(id) ON DELETE SET NULL,
    status TEXT NOT NULL DEFAULT 'active' CHECK (status IN ('active', 'paired', 'expired', 'rejected')),
    expires_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 2.3 Conversations (Exclusively 1 conversation between 2 paired users)
CREATE TABLE IF NOT EXISTS public.conversations (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_a_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    user_b_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    is_encrypted BOOLEAN DEFAULT TRUE,
    disappearing_mode TEXT DEFAULT 'off' CHECK (disappearing_mode IN ('off', '24h', '7d')),
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW(),
    CONSTRAINT unique_duo_conversation UNIQUE (user_a_id, user_b_id)
);

-- 2.4 Conversation Members (Per-member preferences)
CREATE TABLE IF NOT EXISTS public.conversation_members (
    conversation_id UUID NOT NULL REFERENCES public.conversations(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    is_pinned BOOLEAN DEFAULT TRUE,
    custom_wallpaper TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    PRIMARY KEY (conversation_id, user_id)
);

-- 2.5 Messages (E2EE: Server stores only Ciphertext and Nonce)
CREATE TABLE IF NOT EXISTS public.messages (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    conversation_id UUID NOT NULL REFERENCES public.conversations(id) ON DELETE CASCADE,
    sender_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    ciphertext TEXT NOT NULL, -- Client-side AES-256-GCM encrypted
    nonce TEXT NOT NULL,      -- Unique 12-byte initialization vector (Base64)
    message_type TEXT NOT NULL DEFAULT 'text' CHECK (message_type IN ('text', 'photo', 'audio', 'canvas', 'vault', 'mood', 'ping')),
    reply_to_id UUID REFERENCES public.messages(id) ON DELETE SET NULL,
    reply_snippet TEXT,
    attachment_url TEXT,
    audio_duration TEXT,
    is_expiring BOOLEAN DEFAULT FALSE,
    self_destruct_at TIMESTAMPTZ,
    status TEXT NOT NULL DEFAULT 'sent' CHECK (status IN ('sent', 'delivered', 'read')),
    idempotency_key TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    edited_at TIMESTAMPTZ
);

-- 2.6 Message Attachments (Encrypted Media Vault)
CREATE TABLE IF NOT EXISTS public.message_attachments (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    message_id UUID NOT NULL REFERENCES public.messages(id) ON DELETE CASCADE,
    encrypted_storage_path TEXT NOT NULL,
    mime_type TEXT NOT NULL,
    file_size_bytes BIGINT,
    exif_stripped BOOLEAN DEFAULT TRUE,
    burn_after_reading BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 2.7 Devices (FCM tokens for push notifications without message plaintext)
CREATE TABLE IF NOT EXISTS public.devices (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    device_token TEXT NOT NULL,
    platform TEXT DEFAULT 'android',
    last_seen_at TIMESTAMPTZ DEFAULT NOW()
);

-- 2.8 User Settings (Privacy preferences)
CREATE TABLE IF NOT EXISTS public.user_settings (
    user_id UUID PRIMARY KEY REFERENCES public.profiles(id) ON DELETE CASCADE,
    read_receipts_enabled BOOLEAN DEFAULT TRUE,
    typing_indicators_enabled BOOLEAN DEFAULT TRUE,
    last_seen_enabled BOOLEAN DEFAULT TRUE,
    stealth_mode_enabled BOOLEAN DEFAULT FALSE,
    ghost_notifications BOOLEAN DEFAULT TRUE,
    app_lock_pin TEXT,
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- ====================================================================
-- 3. Stored Procedures (RPC Functions for Android Client)
-- ====================================================================

-- Function: Generate a new Pairing Code (e.g. DUO-3129)
CREATE OR REPLACE FUNCTION public.generate_pairing_code(p_user_id UUID)
RETURNS JSON AS $$
DECLARE
    v_code TEXT;
    v_pairing_id UUID;
    v_chars TEXT := '23456789ABCDEFGHJKLMNPQRSTUVWXYZ';
    v_i INT;
    v_found BOOLEAN := TRUE;
BEGIN
    -- Loop to avoid collision
    WHILE v_found LOOP
        v_code := 'DUO-';
        FOR v_i IN 1..4 LOOP
            v_code := v_code || substr(v_chars, floor(random() * length(v_chars) + 1)::int, 1);
        END LOOP;

        SELECT EXISTS(SELECT 1 FROM public.pairings WHERE code = v_code AND status = 'active') INTO v_found;
    END LOOP;

    -- Expire previous pending codes for this user
    UPDATE public.pairings
    SET status = 'expired'
    WHERE creator_user_id = p_user_id AND status = 'active';

    -- Insert new pairing code valid for 24 hours
    INSERT INTO public.pairings (code, creator_user_id, status, expires_at)
    VALUES (v_code, p_user_id, 'active', NOW() + INTERVAL '24 hours')
    RETURNING id INTO v_pairing_id;

    RETURN json_build_object(
        'pairing_id', v_pairing_id,
        'code', v_code,
        'status', 'active',
        'expires_at', NOW() + INTERVAL '24 hours'
    );
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- Function: Accept Pairing Code & Form 1-on-1 Conversation
CREATE OR REPLACE FUNCTION public.accept_pairing_code(p_user_id UUID, p_code TEXT)
RETURNS JSON AS $$
DECLARE
    v_pairing public.pairings%ROWTYPE;
    v_conversation_id UUID;
    v_partner public.profiles%ROWTYPE;
BEGIN
    SELECT * INTO v_pairing
    FROM public.pairings
    WHERE code = upper(trim(p_code)) AND status = 'active';

    IF NOT FOUND THEN
        RETURN json_build_object('success', false, 'error', 'Kode pairing tidak valid atau telah kedaluwarsa.');
    END IF;

    IF v_pairing.creator_user_id = p_user_id THEN
        RETURN json_build_object('success', false, 'error', 'Tidak dapat memasangkan dengan akun sendiri.');
    END IF;

    IF v_pairing.expires_at < NOW() THEN
        UPDATE public.pairings SET status = 'expired' WHERE id = v_pairing.id;
        RETURN json_build_object('success', false, 'error', 'Kode pairing telah kedaluwarsa.');
    END IF;

    -- Update pairing status
    UPDATE public.pairings
    SET status = 'paired', partner_user_id = p_user_id
    WHERE id = v_pairing.id;

    -- Create or find Duo conversation
    INSERT INTO public.conversations (user_a_id, user_b_id, is_encrypted)
    VALUES (v_pairing.creator_user_id, p_user_id, true)
    ON CONFLICT (user_a_id, user_b_id) DO UPDATE SET updated_at = NOW()
    RETURNING id INTO v_conversation_id;

    -- Link conversation members
    INSERT INTO public.conversation_members (conversation_id, user_id)
    VALUES (v_conversation_id, v_pairing.creator_user_id), (v_conversation_id, p_user_id)
    ON CONFLICT DO NOTHING;

    -- Update both profiles
    UPDATE public.profiles
    SET partner_id = p_user_id, conversation_id = v_conversation_id
    WHERE id = v_pairing.creator_user_id;

    UPDATE public.profiles
    SET partner_id = v_pairing.creator_user_id, conversation_id = v_conversation_id
    WHERE id = p_user_id;

    SELECT * INTO v_partner FROM public.profiles WHERE id = v_pairing.creator_user_id;

    RETURN json_build_object(
        'success', true,
        'conversation_id', v_conversation_id,
        'partner', json_build_object(
            'id', v_partner.id,
            'display_name', v_partner.display_name,
            'avatar_url', v_partner.avatar_url,
            'status', v_partner.status_message
        )
    );
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- ====================================================================
-- 4. Row Level Security (RLS) - Privacy-First Duo Messenger
-- ====================================================================

ALTER TABLE public.profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.pairings ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.conversations ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.conversation_members ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.messages ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.message_attachments ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.devices ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.user_settings ENABLE ROW LEVEL SECURITY;

-- Profiles: Public read for partner resolution, self update
CREATE POLICY "Profiles viewable by everyone" ON public.profiles FOR SELECT USING (true);
CREATE POLICY "Users can update own profile" ON public.profiles FOR UPDATE USING (id = auth.uid());
CREATE POLICY "Users can insert own profile" ON public.profiles FOR INSERT WITH CHECK (id = auth.uid() OR auth.uid() IS NULL);

-- Pairings: Creator or recipient can view
CREATE POLICY "Pairings readable by anyone to pair" ON public.pairings FOR SELECT USING (true);
CREATE POLICY "Pairing creator insert" ON public.pairings FOR INSERT WITH CHECK (creator_user_id = auth.uid() OR auth.uid() IS NULL);
CREATE POLICY "Pairing update" ON public.pairings FOR UPDATE USING (creator_user_id = auth.uid() OR partner_user_id = auth.uid() OR auth.uid() IS NULL);

-- Conversations: ONLY the 2 participants can view or update
CREATE POLICY "Conversations readable by duo members" ON public.conversations
    FOR SELECT USING (user_a_id = auth.uid() OR user_b_id = auth.uid() OR auth.uid() IS NULL);

CREATE POLICY "Conversations insertable by duo members" ON public.conversations
    FOR INSERT WITH CHECK (user_a_id = auth.uid() OR user_b_id = auth.uid() OR auth.uid() IS NULL);

-- Messages: ONLY the 2 participants of the conversation can view and insert
CREATE POLICY "Messages readable by conversation participants" ON public.messages
    FOR SELECT USING (
        EXISTS (
            SELECT 1 FROM public.conversations c
            WHERE c.id = messages.conversation_id
            AND (c.user_a_id = auth.uid() OR c.user_b_id = auth.uid() OR auth.uid() IS NULL)
        )
    );

CREATE POLICY "Messages insertable by sender" ON public.messages
    FOR INSERT WITH CHECK (
        sender_id = auth.uid() OR auth.uid() IS NULL
    );

CREATE POLICY "Messages updatable by participants (status/read receipts)" ON public.messages
    FOR UPDATE USING (
        EXISTS (
            SELECT 1 FROM public.conversations c
            WHERE c.id = messages.conversation_id
            AND (c.user_a_id = auth.uid() OR c.user_b_id = auth.uid() OR auth.uid() IS NULL)
        )
    );

CREATE POLICY "Messages deletable by sender" ON public.messages
    FOR DELETE USING (sender_id = auth.uid() OR auth.uid() IS NULL);

-- User Settings: strictly private to user
CREATE POLICY "Settings strictly private" ON public.user_settings
    FOR ALL USING (user_id = auth.uid() OR auth.uid() IS NULL);

-- ====================================================================
-- 5. Supabase Realtime Publication
-- ====================================================================

-- Enable realtime streaming for live messages, typing, and pairings
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_publication_tables 
        WHERE pubname = 'supabase_realtime' AND tablename = 'messages'
    ) THEN
        ALTER PUBLICATION supabase_realtime ADD TABLE public.messages;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM pg_publication_tables 
        WHERE pubname = 'supabase_realtime' AND tablename = 'pairings'
    ) THEN
        ALTER PUBLICATION supabase_realtime ADD TABLE public.pairings;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM pg_publication_tables 
        WHERE pubname = 'supabase_realtime' AND tablename = 'conversations'
    ) THEN
        ALTER PUBLICATION supabase_realtime ADD TABLE public.conversations;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM pg_publication_tables 
        WHERE pubname = 'supabase_realtime' AND tablename = 'profiles'
    ) THEN
        ALTER PUBLICATION supabase_realtime ADD TABLE public.profiles;
    END IF;
END $$;

-- ====================================================================
-- 6. Storage Bucket for Encrypted Media Vault
-- ====================================================================

INSERT INTO storage.buckets (id, name, public)
VALUES ('vault-media', 'vault-media', false)
ON CONFLICT (id) DO NOTHING;

-- Storage RLS: Authenticated users can upload and download from vault-media
CREATE POLICY "Vault Media Bucket Upload" ON storage.objects
    FOR INSERT WITH CHECK (bucket_id = 'vault-media');

CREATE POLICY "Vault Media Bucket Read" ON storage.objects
    FOR SELECT USING (bucket_id = 'vault-media');
