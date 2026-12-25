package com.ibfarm.app

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

data class FarmInfo(
    val id: String,
    val name: String
)

data class CoopInfo(
    val id: String,
    val name: String,
    val description: String
)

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

    suspend fun getMyFarms(): List<FarmInfo> {
        val userId = SupabaseClient.client.auth.currentUserOrNull()?.id
            ?: return emptyList()

        val membershipResult =
            SupabaseClient.client.postgrest["farm_members"].select {
                filter {
                    eq("user_id", userId)
                }
            }

        val memberships =
            kotlinx.serialization.json.Json.parseToJsonElement(
                membershipResult.data
            ).jsonArray

        val farms = mutableListOf<FarmInfo>()

        for (membership in memberships) {
            val farmId = membership.jsonObject["farm_id"]
                ?.jsonPrimitive?.content ?: continue

            val farmResult =
                SupabaseClient.client.postgrest["farms"].select {
                    filter {
                        eq("id", farmId)
                    }
                }

            val farm = kotlinx.serialization.json.Json
                .parseToJsonElement(farmResult.data)
                .jsonArray
                .firstOrNull() ?: continue

            val farmName = farm.jsonObject["name"]
                ?.jsonPrimitive?.content ?: "Peternakan"

            farms.add(
                FarmInfo(
                    id = farmId,
                    name = farmName
                )
            )
        }

        return farms
    }

   
suspend fun getCoops(farmId: String): List<CoopInfo> {
    val result = SupabaseClient.client.postgrest["coops"].select {
        filter {
            eq("farm_id", farmId)
            eq("is_archived", false)
        }
    }

    val items = kotlinx.serialization.json.Json
        .parseToJsonElement(result.data)
        .jsonArray

    return items.map { item ->
        CoopInfo(
            id = item.jsonObject["id"]?.jsonPrimitive?.content ?: "",
            name = item.jsonObject["name"]?.jsonPrimitive?.content ?: "",
            description = item.jsonObject["description"]
                ?.jsonPrimitive?.content ?: ""
        )
    }
}
suspend fun getArchivedCoops(farmId: String): List<CoopInfo> {
    val result = SupabaseClient.client.postgrest["coops"].select {
        filter {
            eq("farm_id", farmId)
            eq("is_archived", true)
        }
    }

    val items = kotlinx.serialization.json.Json
        .parseToJsonElement(result.data)
        .jsonArray

    return items.map { item ->
        CoopInfo(
            id = item.jsonObject["id"]?.jsonPrimitive?.content ?: "",
            name = item.jsonObject["name"]?.jsonPrimitive?.content ?: "",
            description = item.jsonObject["description"]
                ?.jsonPrimitive?.content ?: ""
        )
    }
}

suspend fun createCoop(
    farmId: String,
    name: String,
    description: String
) {
    SupabaseClient.client.postgrest["coops"].insert(
        buildJsonObject {
            put("farm_id", farmId)
            put("name", name.trim())
            put("description", description.trim())
        }
    )
}
suspend fun archiveCoop(coopId: String) {
    SupabaseClient.client.postgrest["coops"].update({
        set("is_archived", true)
    }) {
        filter {
            eq("id", coopId)
        }
    }
}
suspend fun restoreCoop(coopId: String) {
    SupabaseClient.client.postgrest["coops"].update({
        set("is_archived", false)
    }) {
        filter {
            eq("id", coopId)
            eq("is_archived", true)
        }
    }
}

suspend fun deleteArchivedCoop(coopId: String) {
    SupabaseClient.client.postgrest["coops"].delete {
        filter {
            eq("id", coopId)
            eq("is_archived", true)
        }
    }
}

suspend fun getMyFarmId(): String? {
    return getMyFarms().firstOrNull()?.id
}
}
