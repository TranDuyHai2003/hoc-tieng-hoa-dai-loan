package app.hoctienghoa.dailoan

import android.app.Application
import app.hoctienghoa.dailoan.data.Content
import app.hoctienghoa.dailoan.notify.Reminder
import app.hoctienghoa.dailoan.state.Store

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        Graph.init(this)
        Store.load(this)
        Content.load(this)
        runCatching { Reminder.ensureChannel(this) }
    }
}
