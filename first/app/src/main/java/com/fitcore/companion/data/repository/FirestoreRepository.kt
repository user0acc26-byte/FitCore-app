package com.fitcore.companion.data.repository

import com.fitcore.companion.data.model.AnnouncementItem
import com.fitcore.companion.data.model.AttendanceLog
import com.fitcore.companion.data.model.GymClass
import com.fitcore.companion.data.model.GymFacility
import com.fitcore.companion.data.model.NotificationItem
import com.fitcore.companion.data.model.PaymentLog
import com.fitcore.companion.data.model.ProgressRecordItem
import com.fitcore.companion.data.model.ShopProduct
import com.fitcore.companion.data.model.SubscriptionRecord
import com.fitcore.companion.data.model.TrainerProfile
import com.fitcore.companion.data.model.TrainingScheduleItem
import com.fitcore.companion.data.model.WorkoutDay
import com.fitcore.companion.data.model.WorkoutExercise
import com.fitcore.companion.data.model.WorkoutPlanItem
import com.fitcore.companion.data.remote.FitCoreConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.text.SimpleDateFormat
import java.util.Locale

class FirestoreRepository {
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
        FirebaseApp.getInstance(),
        FitCoreConfig.FIRESTORE_DATABASE_ID
    )

    private val dateFormatter = SimpleDateFormat("MMM dd, yyyy", Locale.US)

    private fun observeMemberScopedCollection(
        collectionName: String,
        memberId: String,
        authUid: String
    ): Flow<List<DocumentSnapshot>> = callbackFlow {
        val docsById = linkedMapOf<String, DocumentSnapshot>()
        val registrations = mutableListOf<ListenerRegistration>()

        fun emitMerged() {
            trySend(docsById.values.toList())
        }

        if (memberId.isNotBlank()) {
            registrations += db.collection(collectionName)
                .whereEqualTo("memberId", memberId)
                .addSnapshotListener { snap, err ->
                    if (err != null) return@addSnapshotListener
                    snap?.documents?.forEach { docsById[it.id] = it }
                    emitMerged()
                }
        }

        if (authUid.isNotBlank()) {
            registrations += db.collection(collectionName)
                .whereEqualTo("authUid", authUid)
                .addSnapshotListener { snap, err ->
                    if (err != null) return@addSnapshotListener
                    snap?.documents?.forEach { docsById[it.id] = it }
                    emitMerged()
                }
        }

        awaitClose { registrations.forEach { it.remove() } }
    }

    private fun observePublicCollection(collectionName: String): Flow<List<DocumentSnapshot>> = callbackFlow {
        val registration = db.collection(collectionName)
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                trySend(snap?.documents.orEmpty())
            }
        awaitClose { registration.remove() }
    }

    fun observeSubscriptions(memberId: String, authUid: String): Flow<List<SubscriptionRecord>> =
        callbackFlow {
            val flow = observeMemberScopedCollection("subscriptions", memberId, authUid)
            flow.collect { docs ->
                trySend(docs.map { doc ->
                    val d = doc.data.orEmpty()
                    SubscriptionRecord(
                        id = doc.id,
                        memberId = str(d["memberId"]),
                        planName = str(d["planName"], str(d["packageName"], str(d["name"], "FitCore Membership"))),
                        status = str(d["status"], "Active"),
                        startDate = formatDate(d["startDate"]),
                        endDate = formatDate(d["endDate"]),
                        amount = num(d["amount"] ?: d["price"]) ?: 0.0,
                        currency = str(d["currency"], "PKR"),
                        autoRenew = d["autoRenew"] as? Boolean ?: false
                    )
                })
            }
        }

    fun observeTrainingSchedules(memberId: String, authUid: String): Flow<List<TrainingScheduleItem>> =
        callbackFlow {
            observeMemberScopedCollection("trainingSchedules", memberId, authUid).collect { docs ->
                trySend(docs.map { doc ->
                    val d = doc.data.orEmpty()
                    TrainingScheduleItem(
                        id = doc.id,
                        title = str(d["title"], str(d["sessionType"], "Training Session")),
                        day = str(d["day"], formatDate(d["date"])),
                        time = str(d["time"], str(d["timeSlot"])),
                        trainerName = str(d["trainerName"]),
                        focus = str(d["focus"], str(d["notes"])),
                        status = str(d["status"], "Scheduled")
                    )
                })
            }
        }

    fun observeAttendance(memberId: String, authUid: String): Flow<List<AttendanceLog>> =
        callbackFlow {
            observeMemberScopedCollection("attendance", memberId, authUid).collect { docs ->
                trySend(docs.map { doc ->
                    val d = doc.data.orEmpty()
                    AttendanceLog(
                        id = doc.id,
                        date = formatDate(d["date"] ?: d["checkInDate"] ?: d["createdAt"]),
                        checkInTime = str(d["checkInTime"], str(d["time"])),
                        checkOutTime = str(d["checkOutTime"]),
                        status = str(d["status"], "Present")
                    )
                })
            }
        }

    fun observePayments(memberId: String, authUid: String): Flow<List<PaymentLog>> =
        callbackFlow {
            observeMemberScopedCollection("payments", memberId, authUid).collect { docs ->
                trySend(docs.map { doc ->
                    val d = doc.data.orEmpty()
                    PaymentLog(
                        id = doc.id,
                        amount = num(d["amount"] ?: d["price"]) ?: 0.0,
                        currency = str(d["currency"], "PKR"),
                        method = str(d["method"], str(d["paymentMethod"], "Cash")),
                        status = str(d["status"], "Paid"),
                        date = formatDate(d["date"] ?: d["paidAt"] ?: d["createdAt"]),
                        description = str(d["description"], str(d["planName"], "Membership Fee")),
                        reference = str(d["reference"], doc.id.take(8))
                    )
                })
            }
        }

    fun observeWorkoutPlans(memberId: String, authUid: String): Flow<List<WorkoutPlanItem>> =
        callbackFlow {
            observeMemberScopedCollection("workoutPlans", memberId, authUid).collect { docs ->
                trySend(docs.map { doc ->
                    val d = doc.data.orEmpty()
                    val rawDays = (d["days"] as? List<*>) ?: (d["schedule"] as? List<*>) ?: emptyList<Any>()
                    val parsedDays = rawDays.mapIndexedNotNull { idx, item ->
                        val map = item as? Map<*, *> ?: return@mapIndexedNotNull null
                        val rawExercises = (map["exercises"] as? List<*>) ?: emptyList<Any>()
                        val exercises = rawExercises.mapNotNull { ex ->
                            val exMap = ex as? Map<*, *> ?: return@mapNotNull null
                            WorkoutExercise(
                                name = str(exMap["name"], str(exMap["exercise"])),
                                sets = str(exMap["sets"], "-"),
                                reps = str(exMap["reps"], "-"),
                                rest = str(exMap["rest"]),
                                notes = str(exMap["notes"])
                            )
                        }
                        WorkoutDay(
                            dayLabel = str(map["day"], str(map["dayLabel"], "Day ${idx + 1}")),
                            focus = str(map["focus"], str(map["title"])),
                            exercises = exercises
                        )
                    }
                    WorkoutPlanItem(
                        id = doc.id,
                        title = str(d["title"], str(d["name"], "Assigned Workout Plan")),
                        goal = str(d["goal"]),
                        trainerName = str(d["trainerName"]),
                        trainerNotes = str(d["trainerNotes"], str(d["notes"])),
                        days = parsedDays
                    )
                })
            }
        }

    fun observeProgressRecords(memberId: String, authUid: String): Flow<List<ProgressRecordItem>> =
        callbackFlow {
            observeMemberScopedCollection("progressRecords", memberId, authUid).collect { docs ->
                trySend(docs.map { doc ->
                    val d = doc.data.orEmpty()
                    ProgressRecordItem(
                        id = doc.id,
                        recordedAt = formatDate(d["recordedAt"] ?: d["date"] ?: d["createdAt"]),
                        weight = num(d["weight"]),
                        bodyFat = num(d["bodyFat"]),
                        chest = num(d["chest"]),
                        biceps = num(d["biceps"]),
                        waist = num(d["waist"]),
                        thighs = num(d["thighs"]),
                        shoulders = num(d["shoulders"]),
                        fullBody = num(d["fullBody"]),
                        notes = str(d["notes"])
                    )
                })
            }
        }

    fun observeNotifications(memberId: String, authUid: String): Flow<List<NotificationItem>> =
        callbackFlow {
            observeMemberScopedCollection("notifications", memberId, authUid).collect { docs ->
                trySend(docs.map { doc ->
                    val d = doc.data.orEmpty()
                    NotificationItem(
                        id = doc.id,
                        title = str(d["title"], "Notification"),
                        message = str(d["message"], str(d["body"])),
                        read = (d["read"] as? Boolean) ?: (d["isRead"] as? Boolean) ?: false,
                        createdAt = formatDate(d["createdAt"] ?: d["date"])
                    )
                })
            }
        }

    fun observeFacilities(): Flow<List<GymFacility>> = callbackFlow {
        observePublicCollection("facilities").collect { docs ->
            trySend(docs.map { doc ->
                val d = doc.data.orEmpty()
                GymFacility(
                    id = doc.id,
                    name = str(d["name"], str(d["title"], "Facility")),
                    description = str(d["description"]),
                    zone = str(d["zone"], str(d["category"])),
                    hours = str(d["hours"])
                )
            })
        }
    }

    fun observeClasses(): Flow<List<GymClass>> = callbackFlow {
        observePublicCollection("classes").collect { docs ->
            trySend(docs.map { doc ->
                val d = doc.data.orEmpty()
                GymClass(
                    id = doc.id,
                    title = str(d["title"], str(d["name"], "Group Class")),
                    instructor = str(d["instructor"], str(d["trainerName"])),
                    schedule = str(d["schedule"], str(d["time"])),
                    duration = str(d["duration"]),
                    level = str(d["level"])
                )
            })
        }
    }

    fun observeTrainers(): Flow<List<TrainerProfile>> = callbackFlow {
        observePublicCollection("trainers").collect { docs ->
            trySend(docs.map { doc ->
                val d = doc.data.orEmpty()
                TrainerProfile(
                    id = doc.id,
                    name = str(d["name"], "Coach"),
                    specialty = str(d["specialty"], str(d["specialization"])),
                    experience = str(d["experience"]),
                    bio = str(d["bio"]),
                    phone = str(d["phone"])
                )
            })
        }
    }

    fun observeShopProducts(): Flow<List<ShopProduct>> = callbackFlow {
        observePublicCollection("shopProducts").collect { docs ->
            trySend(docs.map { doc ->
                val d = doc.data.orEmpty()
                ShopProduct(
                    id = doc.id,
                    name = str(d["name"], str(d["title"], "Product")),
                    category = str(d["category"]),
                    price = num(d["price"]) ?: 0.0,
                    inStock = (d["inStock"] as? Boolean) ?: true,
                    description = str(d["description"])
                )
            })
        }
    }

    fun observeAnnouncements(): Flow<List<AnnouncementItem>> = callbackFlow {
        observePublicCollection("announcements").collect { docs ->
            trySend(docs.map { doc ->
                val d = doc.data.orEmpty()
                AnnouncementItem(
                    id = doc.id,
                    title = str(d["title"], "Announcement"),
                    body = str(d["body"], str(d["message"], str(d["content"]))),
                    category = str(d["category"]),
                    publishedAt = formatDate(d["publishedAt"] ?: d["createdAt"] ?: d["date"])
                )
            })
        }
    }

    private fun str(value: Any?, fallback: String = ""): String {
        return when (value) {
            is String -> value.ifBlank { fallback }
            is Number -> value.toString()
            else -> fallback
        }
    }

    private fun num(value: Any?): Double? {
        return when (value) {
            is Number -> value.toDouble()
            is String -> value.toDoubleOrNull()
            else -> null
        }
    }

    private fun formatDate(value: Any?): String {
        return when (value) {
            is Timestamp -> dateFormatter.format(value.toDate())
            is String -> value
            else -> ""
        }
    }
}
