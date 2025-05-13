package no.uio.ifi.in2000.team14.solarsaver.ui.utils

import android.content.Context
import android.net.ConnectivityManager

// Using connectivityManager to check internet-connection. Returns true if connection is valid, else false.
fun isOnline(context: Context): Boolean {
    val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val capabilities =
        connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)
    return (capabilities != null)
}
