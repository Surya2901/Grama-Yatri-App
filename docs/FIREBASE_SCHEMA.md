# Firebase Realtime Database Schema

```json
{
  "routes": {
    "ka-sh102-huliyar-keralapura": {
      "metadata": {
        "title": "SH-102 Huliyar to Keralapura",
        "direction": "Huliyar Bus Stand to Keralapura",
        "totalKm": 149.2
      },
      "pings": {
        "ping-id": {
          "id": "ping-id",
          "routeId": "ka-sh102-huliyar-keralapura",
          "stopId": "shantigrama",
          "reporterName": "Ravi",
          "type": "BUS_PASSED",
          "crowding": "NORMAL",
          "note": "Bus crossed the stand.",
          "timestampMillis": 1700000000000,
          "reliabilityScore": 91
        }
      },
      "alerts": {
        "alert-id": {
          "id": "alert-id",
          "routeId": "ka-sh102-huliyar-keralapura",
          "stopId": "haranahalli",
          "title": "Delay near Haranahalli",
          "body": "Delay near Haranahalli: road work is slowing buses.",
          "severity": "DELAY",
          "source": "Reported by Ravi",
          "reportedAtMillis": 1700000000000,
          "verifiedVotes": 0
        }
      }
    }
  }
}
```

The Android app attaches listeners to `pings` and `alerts`, then recalculates ETAs locally for low latency.
