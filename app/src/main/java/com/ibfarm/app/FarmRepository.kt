
package com.ibfarm.app

import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.Serializable

@Serializable
data class CreateFarmParams(
    val p_farm_name: String
)

object FarmRepository {

    suspend fun createFarm(name: String): String {
        val result = SupabaseClient.client.postgrest.rpc(
            "create_farm",
            CreateFarmParams(name.trim())
        )

        return result.decodeSingle<String>()
    }
}
