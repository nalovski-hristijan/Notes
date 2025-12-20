@file:OptIn(ExperimentalTime::class)

package hnalovski.controllers

import hnalovski.controllers.NoteController.NoteResponse
import hnalovski.database.model.Note
import hnalovski.database.repository.NoteRepository
import org.bson.types.ObjectId
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@RestController
@RequestMapping("/notes")
class NoteController(private val repository: NoteRepository) {

    data class NoteRequest(
        val id: String?,
        val title: String,
        val content: String,
        val color: Long,
        val ownerId: String
    )

    data class NoteResponse(
        val id: String,
        val title: String,
        val content: String,
        val color: Long,
        val createdAt: Instant
    )

    @PostMapping()
    fun save(body: NoteRequest): NoteResponse {
        val note = repository.save(
            Note(
                id = body.id.let { ObjectId(it) } ?: ObjectId.get(),
            title = body.title,
            content = body.content,
            color = body.color,
            createdAt = Clock.System.now(),
            ownerId = ObjectId(body.ownerId)
        ))

        return note.toResponse()

    }

    @GetMapping()
    fun findByOwnerId(@RequestParam(required = true) ownerId: String): List<NoteResponse> {
        return repository.findByOwnerId(ObjectId(ownerId)).map {
            it.toResponse()
        }
    }
}

private fun Note.toResponse() : NoteResponse {

    return NoteResponse(
        id = id.toHexString(),
        title = title,
        content = content,
        color = color,
        createdAt = createdAt
    )
}