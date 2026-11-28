package com.saksham.eventpulse.data.remote

import android.content.Context
import com.saksham.eventpulse.core.Resource
import com.saksham.eventpulse.domain.model.AppNotification
import com.saksham.eventpulse.domain.model.EventRegistration
import com.saksham.eventpulse.domain.model.UserProfile
import com.saksham.eventpulse.domain.model.UserRole
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

data class UserAccountRecord(
    val uid: String,
    val email: String,
    val passwordHash: String,
    val fullName: String,
    val universityName: String,
    val department: String,
    val role: UserRole
)

class CloudSyncEngine(context: Context) {

    private val accountsFile = File(context.filesDir, "cloud_accounts.json")
    private val registrationsFile = File(context.filesDir, "cloud_registrations.json")
    private val savedFile = File(context.filesDir, "cloud_saved.json")
    private val notificationsFile = File(context.filesDir, "cloud_notifications.json")

    private val accountsMap = mutableMapOf<String, UserAccountRecord>() // email -> record
    private val registrationsMap = mutableMapOf<String, MutableList<EventRegistration>>() // userId -> registrations
    private val savedEventsMap = mutableMapOf<String, MutableSet<String>>() // userId -> savedEventIds
    private val notificationsMap = mutableMapOf<String, MutableList<AppNotification>>() // userId -> notifications

    init {
        loadFromStorage()
    }

    @Synchronized
    private fun loadFromStorage() {
        try {
            if (accountsFile.exists()) {
                val jsonStr = accountsFile.readText()
                if (jsonStr.isNotBlank()) {
                    val array = JSONArray(jsonStr)
                    for (i in 0 until array.length()) {
                        val obj = array.getJSONObject(i)
                        val email = obj.getString("email").lowercase()
                        val record = UserAccountRecord(
                            uid = obj.optString("uid", "user_$i"),
                            email = email,
                            passwordHash = obj.getString("passwordHash"),
                            fullName = obj.optString("fullName", "Student"),
                            universityName = obj.optString("universityName", ""),
                            department = obj.optString("department", "Computer Science"),
                            role = UserRole.valueOf(obj.optString("role", "STUDENT"))
                        )
                        accountsMap[email] = record
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @Synchronized
    private fun saveAccountsToStorage() {
        try {
            val array = JSONArray()
            accountsMap.values.forEach { record ->
                val obj = JSONObject().apply {
                    put("uid", record.uid)
                    put("email", record.email)
                    put("passwordHash", record.passwordHash)
                    put("fullName", record.fullName)
                    put("universityName", record.universityName)
                    put("department", record.department)
                    put("role", record.role.name)
                }
                array.put(obj)
            }
            accountsFile.writeText(array.toString())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @Synchronized
    fun signUp(
        fullName: String,
        email: String,
        password: String,
        university: String,
        department: String,
        role: UserRole
    ): Resource<UserProfile> {
        val cleanEmail = email.trim().lowercase()
        if (accountsMap.containsKey(cleanEmail)) {
            return Resource.Error("An account with $cleanEmail already exists. Please sign in.")
        }

        val uid = "user_${UUID.randomUUID().toString().take(8)}"
        val passwordHash = hashPassword(password)
        val record = UserAccountRecord(
            uid = uid,
            email = cleanEmail,
            passwordHash = passwordHash,
            fullName = fullName.trim(),
            universityName = university.trim(),
            department = department.trim(),
            role = role
        )

        accountsMap[cleanEmail] = record
        saveAccountsToStorage()

        val profile = UserProfile(
            uid = uid,
            fullName = record.fullName,
            email = record.email,
            universityName = record.universityName,
            department = record.department,
            role = record.role
        )
        return Resource.Success(profile)
    }

    @Synchronized
    fun signIn(
        email: String,
        password: String
    ): Resource<UserProfile> {
        val cleanEmail = email.trim().lowercase()
        val record = accountsMap[cleanEmail]
            ?: return Resource.Error("No account found for $cleanEmail. Please click 'Sign Up' to create your account.")

        if (record.passwordHash != hashPassword(password)) {
            return Resource.Error("Incorrect password for $cleanEmail. Please check your password and try again.")
        }

        val profile = UserProfile(
            uid = record.uid,
            fullName = record.fullName,
            email = record.email,
            universityName = record.universityName,
            department = record.department,
            role = record.role
        )
        return Resource.Success(profile)
    }

    @Synchronized
    fun updateAccountDetails(
        uid: String,
        fullName: String,
        university: String,
        department: String
    ) {
        val entry = accountsMap.entries.find { it.value.uid == uid }
        if (entry != null) {
            val updated = entry.value.copy(
                fullName = fullName,
                universityName = university,
                department = department
            )
            accountsMap[entry.key] = updated
            saveAccountsToStorage()
        }
    }

    private fun hashPassword(password: String): String {
        return password.hashCode().toString()
    }
}
