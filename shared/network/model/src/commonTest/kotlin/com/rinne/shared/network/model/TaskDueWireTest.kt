package com.rinne.shared.network.model

import com.rinne.shared.network.model.tasks.NetworkTask
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals

class TaskDueWireTest {
    @Test fun `a task's reminder is a moment and is absent from what older servers send`() {
        val wire = """{"id":"task","title":"Read","createdAt":"2026-10-18T00:00:00Z","updatedAt":"2026-10-18T00:00:00Z""""
        val reminded = Json.decodeFromString(NetworkTask.serializer(), wire + ""","remindAt":"2026-10-19T07:30:00Z"}""")

        assertEquals("2026-10-19T07:30:00Z", reminded.remindAt?.toIsoString())
        assertEquals(null, Json.decodeFromString(NetworkTask.serializer(), "$wire}").remindAt)
        assertEquals(true, NetworkTask.Fields.RemindAt in NetworkTask.Fields.All)
    }

    @Test fun `a task due date survives wire decoding and encoding`() {
        val json = Json { ignoreUnknownKeys = true }
        val wire = """{"id":"task","title":"Read","createdAt":"2026-10-18T00:00:00Z","updatedAt":"2026-10-18T00:00:00Z","dueDate":"2026-10-19"}"""
        val task = json.decodeFromString(NetworkTask.serializer(), wire)
        val encoded = json.parseToJsonElement(json.encodeToString(NetworkTask.serializer(), task))
        assertEquals("2026-10-19", encoded.jsonObject["dueDate"]?.jsonPrimitive?.content)
    }
}
