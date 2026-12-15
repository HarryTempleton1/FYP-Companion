package com.example.fypcompanion.reminders

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import android.widget.Toast
import com.example.fypcompanion.util.DateRules

/** Opens the user's calendar app with a pre-filled all-day event. No calendar permission is needed. */
object CalendarHelper {

    fun addToCalendar(context: Context, title: String, description: String, dueDate: Long) {
        // All-day events expect midnight UTC of the day, so strip the time-of-day part
        val dayStart = dueDate - (dueDate % DateRules.ONE_DAY_MS)
        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, title)
            putExtra(CalendarContract.Events.DESCRIPTION, description)
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, dayStart)
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, dayStart)
            putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, true)
        }
        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "No calendar app found on this device", Toast.LENGTH_SHORT).show()
        }
    }
}
