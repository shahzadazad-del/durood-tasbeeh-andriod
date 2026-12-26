package com.example

import android.app.Application
import com.example.data.TasbeehDatabase
import com.example.data.TasbeehRepository
import com.example.notifications.TasbeehFeedbackHelper

class DuroodApp : Application() {
    val database: TasbeehDatabase by lazy { TasbeehDatabase.getInstance(this) }
    val repository: TasbeehRepository by lazy { TasbeehRepository(database.tasbeehDao(), database) }
    val feedbackHelper: TasbeehFeedbackHelper by lazy { TasbeehFeedbackHelper(this) }
}
