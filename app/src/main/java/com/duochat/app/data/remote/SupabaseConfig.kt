package com.duochat.app.data.remote

/**
 * Konfigurasi kredensial Supabase untuk DuoChat.
 * 
 * Pengguna dapat mengganti SUPABASE_URL dan SUPABASE_ANON_KEY
 * dengan nilai dari project Supabase mereka di Dashboard > Project Settings > API.
 */
object SupabaseConfig {
    // URL project Supabase DuoChat
    var SUPABASE_URL: String = "https://vottzaihhxsxwdtfgkgh.supabase.co"

    // Anon public API key Supabase
    var SUPABASE_ANON_KEY: String = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InZvdHR6YWloaHhzeHdkdGZna2doIiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODk1MzkyNTMsImV4cCI6MjEwNTExNTI1M30.RMlAp0FBqD3FW9QIRDxv9zxTR3A5j_S9d9qMIYNIpTI"

    // Web Client ID dari Google Cloud Console
    var GOOGLE_WEB_CLIENT_ID: String = "264488638475-k2ni1mt2kojkooe6e9n3cnpal1aqp0d4.apps.googleusercontent.com"

    // Storage bucket name untuk media brankas privat
    const val STORAGE_BUCKET_VAULT: String = "vault-media"

    // Nama publication realtime
    const val REALTIME_CHANNEL_CHAT: String = "realtime:public:messages"
}
