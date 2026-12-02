package app.pelobreak

import android.app.Application
import com.flyfishxu.kadb.cert.KadbCert
import com.flyfishxu.kadb.cert.OkioFilePrivateKeyStore
import okio.Path.Companion.toOkioPath
import java.io.File

class PeloBreakApp : Application() {
    override fun onCreate() {
        super.onCreate()

        // Keep one ADB key on the phone. The bike authorises this key once, and
        // every later connection reuses it.
        KadbCert.configure(
            store = OkioFilePrivateKeyStore(File(filesDir, "adbkey").toOkioPath())
        )
    }
}
