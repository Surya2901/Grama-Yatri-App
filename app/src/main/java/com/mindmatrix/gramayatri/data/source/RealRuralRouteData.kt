package com.mindmatrix.gramayatri.data.source

import com.mindmatrix.gramayatri.data.model.ResearchSource
import com.mindmatrix.gramayatri.data.model.RouteProfile
import com.mindmatrix.gramayatri.data.model.RouteStop

object RealRuralRouteData {
    val sh102Route = RouteProfile(
        id = "ka-sh102-huliyar-keralapura",
        title = "SH-102 Huliyar to Keralapura",
        subtitle = "Rural connector through Tumakuru and Hassan villages",
        direction = "Huliyar Bus Stand to Keralapura",
        totalKm = 149.2,
        scheduledStartHour = 7,
        scheduledStartMinute = 10,
        defaultStopId = "shantigrama",
        stops = listOf(
            RouteStop(
                id = "huliyar",
                name = "Huliyar Bus Stand",
                district = "Tumakuru",
                kmFromStart = 0.0,
                segmentMinutesFromPrevious = 0,
                villageNeed = "Market access, college trips, and taluk connections"
            ),
            RouteStop(
                id = "jayachamarajapura",
                name = "Jayachamarajapura",
                district = "Tumakuru",
                kmFromStart = 15.0,
                segmentMinutesFromPrevious = 26,
                villageNeed = "First village cluster after Huliyar"
            ),
            RouteStop(
                id = "arsikere",
                name = "Arsikere",
                district = "Hassan",
                kmFromStart = 48.0,
                segmentMinutesFromPrevious = 52,
                villageNeed = "Rail link, markets, and higher education"
            ),
            RouteStop(
                id = "haranahalli",
                name = "Haranahalli",
                district = "Hassan",
                kmFromStart = 61.0,
                segmentMinutesFromPrevious = 20,
                villageNeed = "Village stop with shared auto dependency"
            ),
            RouteStop(
                id = "shantigrama",
                name = "Shantigrama",
                district = "Hassan",
                kmFromStart = 85.0,
                segmentMinutesFromPrevious = 42,
                villageNeed = "NH-75 crossing and transfer point"
            ),
            RouteStop(
                id = "hariharapura",
                name = "Hariharapura",
                district = "Hassan",
                kmFromStart = 102.0,
                segmentMinutesFromPrevious = 31,
                villageNeed = "Agricultural worker commute"
            ),
            RouteStop(
                id = "holenarasipura",
                name = "Holenarasipura",
                district = "Hassan",
                kmFromStart = 117.0,
                segmentMinutesFromPrevious = 27,
                villageNeed = "Taluk services and hospital access"
            ),
            RouteStop(
                id = "niduvani",
                name = "Niduvani",
                district = "Hassan",
                kmFromStart = 128.0,
                segmentMinutesFromPrevious = 19,
                villageNeed = "Small-village stop with sparse service"
            ),
            RouteStop(
                id = "nerale",
                name = "Nerale",
                district = "Hassan",
                kmFromStart = 139.0,
                segmentMinutesFromPrevious = 18,
                villageNeed = "Last rural cluster before Keralapura"
            ),
            RouteStop(
                id = "keralapura",
                name = "Keralapura",
                district = "Hassan",
                kmFromStart = 149.2,
                segmentMinutesFromPrevious = 20,
                villageNeed = "Endpoint village connection"
            )
        ),
        sources = listOf(
            ResearchSource(
                title = "State Highway 102 route details",
                url = "https://en.wikipedia.org/wiki/State_Highway_102_(Karnataka)"
            ),
            ResearchSource(
                title = "Karnataka state highway route listing",
                url = "https://wiki.aaroads.com/wiki/List_of_state_highways_in_Karnataka"
            ),
            ResearchSource(
                title = "KSRTC official transport portal",
                url = "https://www.ksrtc.in/"
            )
        )
    )
}
