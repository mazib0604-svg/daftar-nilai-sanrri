
package com.ibfarm.app

import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

object FarmRepository {

    suspend fun createFarm(name: String): String {
        val result = SupabaseClient.client.postgrest.rpc(
            function = "create_farm",
            parameters = buildJsonObject {
                put("p_farm_name", name.trim())
            }
        )

        return result.data.trim('"')
    }
}
