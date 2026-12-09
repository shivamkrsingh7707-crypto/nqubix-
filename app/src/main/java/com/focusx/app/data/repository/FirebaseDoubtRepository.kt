package com.focusx.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

data class LiveDoubtMessage(
    val docId: String = "",
    val channel: String = "Mathematics",
    val authorName: String = "Student",
    val authorUid: String = "",
    val isMe: Boolean = false,
    val message: String = "",
    val isSolved: Boolean = false,
    val timestamp: Long = 0L
)

class FirebaseDoubtRepository {
    private val auth: FirebaseAuth? by lazy { runCatching { FirebaseAuth.getInstance() }.getOrNull() }
    private val firestore: FirebaseFirestore? by lazy { runCatching { FirebaseFirestore.getInstance() }.getOrNull() }

    suspend fun ensureSignedIn(): String? {
        val firebaseAuth = auth ?: return null
        val current = firebaseAuth.currentUser
        if (current != null) return current.uid
        return runCatching {
            firebaseAuth.signInAnonymously().await().user?.uid
        }.getOrNull()
    }

    fun observeChannelMessages(channel: String): Flow<List<LiveDoubtMessage>> = callbackFlow {
        val db = firestore
        if (db == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val uid = ensureSignedIn() ?: ""
        val ref = db.collection("channels")
            .document(channel)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .limitToLast(100)

        val registration = ref.addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) {
                return@addSnapshotListener
            }
            val list = snapshot.documents.mapNotNull { doc ->
                val msgText = doc.getString("message") ?: return@mapNotNull null
                val authorUid = doc.getString("authorUid") ?: ""
                LiveDoubtMessage(
                    docId = doc.id,
                    channel = doc.getString("channel") ?: channel,
                    authorName = doc.getString("authorName") ?: "Student",
                    authorUid = authorUid,
                    isMe = authorUid.isNotEmpty() && authorUid == uid,
                    message = msgText,
                    isSolved = doc.getBoolean("isSolved") ?: false,
                    timestamp = doc.getLong("timestamp") ?: 0L
                )
            }
            trySend(list)
        }

        awaitClose { registration.remove() }
    }

    suspend fun sendMessage(channel: String, authorName: String, text: String) {
        val db = firestore ?: return
        val uid = ensureSignedIn() ?: return
        val payload = hashMapOf(
            "channel" to channel,
            "authorName" to authorName.ifBlank { "Student" },
            "authorUid" to uid,
            "message" to text.trim(),
            "isSolved" to false,
            "timestamp" to System.currentTimeMillis()
        )
        runCatching {
            db.collection("channels")
                .document(channel)
                .collection("messages")
                .add(payload)
                .await()
        }
    }

    suspend fun toggleSolved(channel: String, docId: String, currentSolved: Boolean) {
        val db = firestore ?: return
        ensureSignedIn() ?: return
        runCatching {
            db.collection("channels")
                .document(channel)
                .collection("messages")
                .document(docId)
                .update("isSolved", !currentSolved)
                .await()
        }
    }

    suspend fun deleteMessage(channel: String, docId: String) {
        val db = firestore ?: return
        ensureSignedIn() ?: return
        runCatching {
            db.collection("channels")
                .document(channel)
                .collection("messages")
                .document(docId)
                .delete()
                .await()
        }
    }
}
