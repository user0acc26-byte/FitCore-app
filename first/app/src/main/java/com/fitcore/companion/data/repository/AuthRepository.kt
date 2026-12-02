package com.fitcore.companion.data.repository

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.fitcore.companion.data.model.MemberProfile
import com.fitcore.companion.data.model.PortalAccountType
import com.fitcore.companion.data.model.WebsiteUserProfile
import com.fitcore.companion.data.remote.FitCoreConfig
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

data class AuthSessionResult(
    val user: FirebaseUser,
    val portalType: PortalAccountType,
    val member: MemberProfile? = null,
    val websiteUser: WebsiteUserProfile? = null
)

class AuthRepository {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
        FirebaseApp.getInstance(),
        FitCoreConfig.FIRESTORE_DATABASE_ID
    )

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    suspend fun getIdToken(forceRefresh: Boolean = false): Result<String> = runCatching {
        val user = auth.currentUser ?: throw IllegalStateException("Not signed in")
        val tokenResult = user.getIdToken(forceRefresh).await()
        tokenResult.token ?: throw IllegalStateException("Unable to fetch Firebase ID token")
    }

    suspend fun signInWithEmail(
        email: String,
        password: String,
        portalType: PortalAccountType
    ): Result<AuthSessionResult> = runCatching {
        val authResult = auth.signInWithEmailAndPassword(email.trim(), password).await()
        val user = authResult.user ?: throw IllegalStateException("Sign-in succeeded without user")
        resolveSession(user, portalType)
    }

    suspend fun signUpWebsiteUser(
        name: String,
        email: String,
        password: String
    ): Result<AuthSessionResult> = runCatching {
        val authResult = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        val user = authResult.user ?: throw IllegalStateException("Account creation failed")
        val profile = WebsiteUserProfile(
            uid = user.uid,
            email = email.trim(),
            displayName = name.trim(),
            role = "website_user"
        )
        upsertWebsiteUser(profile)
        AuthSessionResult(user = user, portalType = PortalAccountType.WEBSITE_USER, websiteUser = profile)
    }

    suspend fun signInWithGoogle(
        activityContext: Context,
        portalType: PortalAccountType
    ): Result<AuthSessionResult> = runCatching {
        val credentialManager = CredentialManager.create(activityContext)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(FitCoreConfig.GOOGLE_WEB_CLIENT_ID)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        val credentialResponse = credentialManager.getCredential(
            request = request,
            context = activityContext
        )

        val googleCredential = GoogleIdTokenCredential.createFrom(credentialResponse.credential.data)
        val firebaseCred = GoogleAuthProvider.getCredential(googleCredential.idToken, null)
        val authResult = auth.signInWithCredential(firebaseCred).await()
        val user = authResult.user ?: throw IllegalStateException("Google Sign-In failed")
        resolveSession(user, portalType)
    }

    suspend fun resolveSession(
        user: FirebaseUser,
        portalType: PortalAccountType
    ): AuthSessionResult {
        return when (portalType) {
            PortalAccountType.MEMBER -> {
                val member = findMemberForUser(user)
                    ?: throw IllegalStateException("No matching FitCore member record found for ${user.email ?: user.uid}. Try Website User portal.")
                AuthSessionResult(user = user, portalType = PortalAccountType.MEMBER, member = member)
            }
            PortalAccountType.WEBSITE_USER -> {
                val profile = fetchOrCreateWebsiteUser(user)
                AuthSessionResult(user = user, portalType = PortalAccountType.WEBSITE_USER, websiteUser = profile)
            }
        }
    }

    suspend fun findMemberForUser(user: FirebaseUser): MemberProfile? {
        val byUid = db.collection("members")
            .whereEqualTo("authUid", user.uid)
            .limit(1)
            .get()
            .await()

        val doc = if (!byUid.isEmpty) {
            byUid.documents.first()
        } else {
            val email = user.email?.trim().orEmpty()
            if (email.isBlank()) null
            else {
                val byEmail = db.collection("members")
                    .whereEqualTo("email", email)
                    .limit(1)
                    .get()
                    .await()
                byEmail.documents.firstOrNull()
            }
        } ?: return null

        val data = doc.data ?: return null
        return MemberProfile(
            id = doc.id,
            authUid = (data["authUid"] as? String).orEmpty().ifBlank { user.uid },
            email = (data["email"] as? String).orEmpty(),
            name = (data["name"] as? String)
                ?: (data["fullName"] as? String)
                ?: user.displayName.orEmpty(),
            phone = (data["phone"] as? String).orEmpty(),
            status = (data["status"] as? String) ?: "Active",
            trainerId = (data["trainerId"] as? String).orEmpty(),
            trainerName = (data["trainerName"] as? String).orEmpty(),
            mustChangePassword = (data["mustChangePassword"] as? Boolean) ?: false,
            goal = (data["goal"] as? String).orEmpty()
        )
    }

    private suspend fun fetchOrCreateWebsiteUser(user: FirebaseUser): WebsiteUserProfile {
        val docRef = db.collection("websiteUsers").document(user.uid)
        val snap = docRef.get().await()
        if (snap.exists()) {
            val data = snap.data.orEmpty()
            return WebsiteUserProfile(
                uid = user.uid,
                email = (data["email"] as? String) ?: user.email.orEmpty(),
                displayName = (data["displayName"] as? String)
                    ?: (data["name"] as? String)
                    ?: user.displayName.orEmpty(),
                role = (data["role"] as? String) ?: "website_user"
            )
        }
        val created = WebsiteUserProfile(
            uid = user.uid,
            email = user.email.orEmpty(),
            displayName = user.displayName.orEmpty().ifBlank { user.email?.substringBefore("@").orEmpty() },
            role = "website_user"
        )
        upsertWebsiteUser(created)
        return created
    }

    private suspend fun upsertWebsiteUser(profile: WebsiteUserProfile) {
        val payload = hashMapOf(
            "uid" to profile.uid,
            "email" to profile.email,
            "displayName" to profile.displayName,
            "name" to profile.displayName,
            "role" to profile.role,
            "updatedAt" to FieldValue.serverTimestamp(),
            "createdAt" to FieldValue.serverTimestamp()
        )
        db.collection("websiteUsers").document(profile.uid).set(payload).await()
    }

    suspend fun updateMemberPassword(memberId: String, newPassword: String): Result<Unit> = runCatching {
        val user = auth.currentUser ?: throw IllegalStateException("Not authenticated")
        user.updatePassword(newPassword).await()
        if (memberId.isNotBlank()) {
            db.collection("members").document(memberId)
                .update("mustChangePassword", false)
                .await()
        }
    }

    fun signOut() {
        auth.signOut()
    }
}
