package com.fitcore.companion.data.model

import kotlinx.serialization.Serializable

enum class PortalAccountType {
    MEMBER,
    WEBSITE_USER
}

data class MemberProfile(
    val id: String = "",
    val authUid: String = "",
    val email: String = "",
    val name: String = "",
    val phone: String = "",
    val status: String = "Active",
    val trainerId: String = "",
    val trainerName: String = "",
    val mustChangePassword: Boolean = false,
    val goal: String = ""
)

data class WebsiteUserProfile(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val role: String = "website_user"
)

data class SubscriptionRecord(
    val id: String = "",
    val memberId: String = "",
    val planName: String = "",
    val status: String = "Active",
    val startDate: String = "",
    val endDate: String = "",
    val amount: Double = 0.0,
    val currency: String = "PKR",
    val autoRenew: Boolean = false
)

data class TrainingScheduleItem(
    val id: String = "",
    val title: String = "",
    val day: String = "",
    val time: String = "",
    val trainerName: String = "",
    val focus: String = "",
    val status: String = "Scheduled"
)

data class AttendanceLog(
    val id: String = "",
    val date: String = "",
    val checkInTime: String = "",
    val checkOutTime: String = "",
    val status: String = "Present"
)

data class PaymentLog(
    val id: String = "",
    val amount: Double = 0.0,
    val currency: String = "PKR",
    val method: String = "",
    val status: String = "Paid",
    val date: String = "",
    val description: String = "",
    val reference: String = ""
)

data class WorkoutExercise(
    val name: String = "",
    val sets: String = "",
    val reps: String = "",
    val rest: String = "",
    val notes: String = ""
)

data class WorkoutDay(
    val dayLabel: String = "",
    val focus: String = "",
    val exercises: List<WorkoutExercise> = emptyList()
)

data class WorkoutPlanItem(
    val id: String = "",
    val title: String = "",
    val goal: String = "",
    val trainerName: String = "",
    val trainerNotes: String = "",
    val days: List<WorkoutDay> = emptyList()
)

data class ProgressRecordItem(
    val id: String = "",
    val recordedAt: String = "",
    val weight: Double? = null,
    val bodyFat: Double? = null,
    val chest: Double? = null,
    val biceps: Double? = null,
    val waist: Double? = null,
    val thighs: Double? = null,
    val shoulders: Double? = null,
    val fullBody: Double? = null,
    val notes: String = ""
)

data class NotificationItem(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val read: Boolean = false,
    val createdAt: String = ""
)

data class GymFacility(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val zone: String = "",
    val hours: String = ""
)

data class GymClass(
    val id: String = "",
    val title: String = "",
    val instructor: String = "",
    val schedule: String = "",
    val duration: String = "",
    val level: String = ""
)

data class TrainerProfile(
    val id: String = "",
    val name: String = "",
    val specialty: String = "",
    val experience: String = "",
    val bio: String = "",
    val phone: String = ""
)

data class ShopProduct(
    val id: String = "",
    val name: String = "",
    val category: String = "",
    val price: Double = 0.0,
    val inStock: Boolean = true,
    val description: String = ""
)

data class AnnouncementItem(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "",
    val publishedAt: String = ""
)

@Serializable
data class FitnessPlanRequest(
    val fitnessGoal: String,
    val targetWeight: Double? = null,
    val weeklyWorkoutDays: Int,
    val experienceLevel: String,
    val notes: String = "",
    val currentWeight: Double? = null
)

@Serializable
data class FitnessPlanSplitDay(
    val day: String = "",
    val focus: String = "",
    val summary: String = ""
)

@Serializable
data class FitnessPlanResponse(
    val estimatedDays: Int = 0,
    val estimatedTimelineLabel: String = "",
    val weeklyPace: String = "",
    val milestones: List<String> = emptyList(),
    val weeklySplit: List<FitnessPlanSplitDay> = emptyList(),
    val nutritionTips: List<String> = emptyList()
)

@Serializable
data class ChatHistoryTurn(
    val role: String,
    val content: String
)

@Serializable
data class MemberContextPayload(
    val name: String = "",
    val goal: String = "",
    val latestWeightKg: Double? = null,
    val latestBodyFatPct: Double? = null,
    val activePlanTitle: String = ""
)

@Serializable
data class HealthChatRequest(
    val message: String,
    val history: List<ChatHistoryTurn> = emptyList(),
    val memberContext: MemberContextPayload? = null
)

@Serializable
data class HealthChatResponse(
    val reply: String = ""
)
