package com.titoodev.h_gym.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.titoodev.h_gym.data.local.database.HGymDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object DataExportManager {

    /**
     * Exports all local Room database contents into a formatted JSON file in filesDir.
     */
    suspend fun exportUserDataToJson(context: Context): File = withContext(Dispatchers.IO) {
        val db = HGymDatabase.getDatabase(context)

        val user = db.userDao().getUser().firstOrNull()
        val uid = user?.uid ?: "local_guest"

        val measurements = db.bodyMeasurementDao().getAllMeasurementsByUid(uid).firstOrNull() ?: emptyList()
        val workouts = db.workoutDao().getAllWorkoutsWithSetsByUid(uid).firstOrNull() ?: emptyList()
        val exercises = db.exerciseDao().getAllExercisesByUid(uid).firstOrNull() ?: emptyList()
        val foodLogs = db.foodDao().getAllFoodLogsByUid(uid).firstOrNull() ?: emptyList()
        val profileHistory = db.userProfileHistoryDao().getProfileHistory(uid).firstOrNull() ?: emptyList()

        val rootJson = JSONObject()

        // User Object
        if (user != null) {
            val userJson = JSONObject().apply {
                put("uid", user.uid)
                put("name", user.name)
                put("email", user.email)
                put("sex", user.sex ?: "")
                put("height", user.height ?: 0f)
                put("currentWeight", user.currentWeight ?: 0f)
                put("goals", user.goals)
                put("experienceLevel", user.experienceLevel)
                put("trainingFrequency", user.trainingFrequency)
                put("preferredTrainingType", user.preferredTrainingType)
                put("preferredUnit", user.preferredUnit)
            }
            rootJson.put("userProfile", userJson)
        }

        // Measurements
        val mArray = JSONArray()
        for (m in measurements) {
            mArray.put(JSONObject().apply {
                put("weight", m.weight)
                put("chest", m.chest ?: 0f)
                put("waist", m.waist ?: 0f)
                put("hips", m.hips ?: 0f)
                put("arm", m.arm ?: 0f)
                put("forearm", m.forearm ?: 0f)
                put("thigh", m.thigh ?: 0f)
                put("calf", m.calf ?: 0f)
                put("bodyFatPercentage", m.bodyFatPercentage ?: 0f)
                put("timestamp", m.timestamp)
            })
        }
        rootJson.put("bodyMeasurements", mArray)

        // Exercises
        val exArray = JSONArray()
        for (e in exercises) {
            exArray.put(JSONObject().apply {
                put("id", e.id)
                put("name", e.name)
                put("muscleGroup", e.muscleGroup)
                put("equipment", e.equipment ?: "")
                put("description", e.description ?: "")
                put("isCustom", e.isCustom)
            })
        }
        rootJson.put("exercises", exArray)

        // Workouts
        val wArray = JSONArray()
        for (wWithSets in workouts) {
            val w = wWithSets.workout
            val setsArray = JSONArray()
            for (s in wWithSets.sets) {
                setsArray.put(JSONObject().apply {
                    put("exerciseId", s.exerciseId)
                    put("setNumber", s.setNumber)
                    put("weight", s.weight)
                    put("reps", s.reps)
                    put("rirOrRpe", s.rirOrRpe ?: 0f)
                    put("restSeconds", s.restSeconds ?: 0)
                    put("durationSeconds", s.durationSeconds)
                    put("unit", s.unit)
                    put("notes", s.notes ?: "")
                })
            }
            wArray.put(JSONObject().apply {
                put("title", w.title)
                put("date", w.date)
                put("durationSeconds", w.durationSeconds)
                put("notes", w.notes ?: "")
                put("sets", setsArray)
            })
        }
        rootJson.put("workouts", wArray)

        // Food Logs
        val fArray = JSONArray()
        for (f in foodLogs) {
            fArray.put(JSONObject().apply {
                put("mealType", f.mealType)
                put("foodName", f.foodName)
                put("calories", f.calories)
                put("description", f.description ?: "")
                put("timestamp", f.timestamp)
            })
        }
        rootJson.put("foodLogs", fArray)

        // Profile Audit History
        val hArray = JSONArray()
        for (h in profileHistory) {
            hArray.put(JSONObject().apply {
                put("fieldName", h.fieldName)
                put("previousValue", h.previousValue ?: "")
                put("newValue", h.newValue)
                put("timestamp", h.timestamp)
            })
        }
        rootJson.put("profileHistory", hArray)

        val exportFile = File(context.filesDir, "hgym_export_${System.currentTimeMillis()}.json")
        exportFile.writeText(rootJson.toString(2))
        exportFile
    }

    /**
     * Opens Android Native Share Sheet for the exported JSON backup file.
     */
    fun shareExportedFile(context: Context, file: File) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Compartir Copia de Seguridad H-GYM"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Purges local Room database tables and deletes Firestore documents if user is logged in,
     * as well as deleting physical photos files.
     */
    suspend fun deleteUserAccountAndData(context: Context) = withContext(Dispatchers.IO) {
        val auth = FirebaseAuth.getInstance()
        val currentUser = auth.currentUser

        if (currentUser != null) {
            try {
                val firestore = FirebaseFirestore.getInstance()
                firestore.collection("users").document(currentUser.uid).delete().await()
                currentUser.delete().await()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        val db = HGymDatabase.getDatabase(context)
        db.clearAllTables()

        // Delete local physical photos
        try {
            File(context.filesDir, "meal_photos").deleteRecursively()
            File(context.filesDir, "evolution_photos").deleteRecursively()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
