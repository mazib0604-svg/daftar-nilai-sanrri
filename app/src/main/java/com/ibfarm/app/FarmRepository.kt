
package com.ibfarm.app

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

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

    suspend fun getMyFarmId(): String? {
        val userId = SupabaseClient.client.auth.currentUserOrNull()?.id
            ?: return null

        val result = SupabaseClient.client.postgrest["farm_members"]
            .select {
                filter {
                    eq("user_id", userId)
                }
            }

        val json = kotlinx.serialization.json.Json.parseToJsonElement(result.data)

        val first = json.jsonArray.firstOrNull() ?: return null

        return first.jsonObject["farm_id"]?.jsonPrimitive?.content
    }
}
