
package com.ibfarm.app

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest

object SupabaseClient {

    val client = createSupabaseClient(
        supabaseUrl = "https://aeedbkgcwghnmahaxwbw.supabase.co",
        supabaseKey = "sb_publishable_iwF7GrnevtJBooSplb4WSQ_2jti_lR7"
    ) {
        install(Auth) {
    host = "reset-password"
    scheme = "ibfarm"
}

install(Postgrest)
    }
}
