package com.saksham.eventpulse.data.remote.api

object NetworkConfig {
    // Android Emulator standard loopback host is 10.0.2.2
    // For physical devices on local network: replace with server LAN IP (e.g. http://192.168.1.10:5000/api/v1/)
    // For production cloud server: replace with production domain (e.g. https://api.eventpulse.app/api/v1/)
    var BASE_URL: String = "http://10.0.2.2:5000/api/v1/"
}
