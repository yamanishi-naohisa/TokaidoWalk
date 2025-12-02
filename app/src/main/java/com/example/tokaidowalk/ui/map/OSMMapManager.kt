package com.example.tokaidowalk.ui.map

import android.content.Context
import android.graphics.Color
import android.preference.PreferenceManager
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import com.example.tokaidowalk.data.database.GpsTrackPoint
import com.example.tokaidowalk.data.models.Station

class OSMMapManager(private val context: Context) {

    companion object {
        private const val DEFAULT_ZOOM = 15.0
        private const val MIN_ZOOM = 5.0
        private const val MAX_ZOOM = 20.0
        private val NIHONBASHI = GeoPoint(35.6833, 139.7744)
    }

    fun initializeOSMConfig(context: Context) {
        Configuration.getInstance().apply {
            load(context, PreferenceManager.getDefaultSharedPreferences(context))
            userAgentValue = context.packageName
            osmdroidTileCache = context.getExternalFilesDir(null)
        }
    }

    fun setupMapView(mapView: MapView) {
        mapView.apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            minZoomLevel = MIN_ZOOM
            maxZoomLevel = MAX_ZOOM
            controller.setZoom(DEFAULT_ZOOM)
            controller.setCenter(NIHONBASHI)
        }
    }

    fun addMyLocationOverlay(mapView: MapView): MyLocationNewOverlay {
        val locationOverlay = MyLocationNewOverlay(
            GpsMyLocationProvider(context),
            mapView
        ).apply {
            enableMyLocation()
            enableFollowLocation()
        }

        mapView.overlays.add(locationOverlay)
        mapView.invalidate()

        return locationOverlay
    }

    fun moveToLocation(
        mapView: MapView,
        latitude: Double,
        longitude: Double,
        zoom: Double = DEFAULT_ZOOM,
        animate: Boolean = true
    ) {
        val geoPoint = GeoPoint(latitude, longitude)
        if (animate) {
            mapView.controller.animateTo(geoPoint, zoom, 500L)
        } else {
            mapView.controller.setZoom(zoom)
            mapView.controller.setCenter(geoPoint)
        }
    }
}

class RouteDrawingManager(private val mapView: MapView) {

    private var currentPolyline: Polyline? = null
    private val points = mutableListOf<GeoPoint>()

    companion object {
        private const val ROUTE_COLOR = Color.BLUE
        private const val ROUTE_WIDTH = 8f
    }

    fun startNewRoute(color: Int = ROUTE_COLOR, width: Float = ROUTE_WIDTH) {
        clearRoute()

        currentPolyline = Polyline(mapView).apply {
            outlinePaint.color = color
            outlinePaint.strokeWidth = width
        }

        mapView.overlays.add(currentPolyline)
    }

    fun addPoint(latitude: Double, longitude: Double) {
        val geoPoint = GeoPoint(latitude, longitude)
        points.add(geoPoint)

        currentPolyline?.let { polyline ->
            polyline.setPoints(points)
            mapView.invalidate()
        }
    }

    fun addPoints(latLngList: List<Pair<Double, Double>>) {
        val geoPoints = latLngList.map { GeoPoint(it.first, it.second) }
        points.addAll(geoPoints)

        currentPolyline?.let { polyline ->
            polyline.setPoints(points)
            mapView.invalidate()
        }
    }

    fun clearRoute() {
        currentPolyline?.let { mapView.overlays.remove(it) }
        currentPolyline = null
        points.clear()
        mapView.invalidate()
    }

    fun zoomToRoute() {
        if (points.isEmpty()) return

        val boundingBox = org.osmdroid.util.BoundingBox.fromGeoPoints(points)
        mapView.zoomToBoundingBox(boundingBox, true, 100)
    }
}

class MarkerManager(private val mapView: MapView, private val context: Context) {

    private val markers = mutableMapOf<String, Marker>()

    fun addMarker(
        id: String,
        latitude: Double,
        longitude: Double,
        title: String,
        snippet: String? = null
    ): Marker {
        removeMarker(id)

        val marker = Marker(mapView).apply {
            position = GeoPoint(latitude, longitude)
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            this.title = title
            this.snippet = snippet
        }

        markers[id] = marker
        mapView.overlays.add(marker)
        mapView.invalidate()

        return marker
    }

    fun addStationMarker(station: Station) {
        addMarker(
            id = "station_${station.number}",
            latitude = station.latitude,
            longitude = station.longitude,
            title = station.name,
            snippet = "${station.modernName} - ${station.description}"
        )
    }

    fun addStationMarkers(stations: List<Station>) {
        stations.forEach { addStationMarker(it) }
    }

    fun removeMarker(id: String) {
        markers[id]?.let { marker ->
            mapView.overlays.remove(marker)
            markers.remove(id)
            mapView.invalidate()
        }
    }

    fun clearAllMarkers() {
        markers.values.forEach { mapView.overlays.remove(it) }
        markers.clear()
        mapView.invalidate()
    }

    fun updateCurrentLocationMarker(latitude: Double, longitude: Double) {
        addMarker(
            id = "current_location",
            latitude = latitude,
            longitude = longitude,
            title = "現在地"
        )
    }
}

class VirtualTokaidoOverlay(
    private val mapView: MapView,
    private val routeManager: RouteDrawingManager
) {

    fun showFullTokaidoRoute() {
        val allStations = com.example.tokaidowalk.data.models.TokaidoData.getAllStations()
        val points = allStations.map { it.latitude to it.longitude }

        routeManager.startNewRoute(
            color = Color.parseColor("#FF6B6B"),
            width = 5f
        )
        routeManager.addPoints(points)
    }
}

class ReplayManager(
    private val mapView: MapView,
    private val routeManager: RouteDrawingManager,
    private val markerManager: MarkerManager
) {

    private var isReplaying = false
    private var currentReplayIndex = 0
    private var replayPoints = listOf<GpsTrackPoint>()

    fun startReplay(trackPoints: List<GpsTrackPoint>) {
        if (trackPoints.isEmpty()) return

        replayPoints = trackPoints
        currentReplayIndex = 0
        isReplaying = true

        routeManager.clearRoute()
        routeManager.startNewRoute()

        val firstPoint = trackPoints.first()
        OSMMapManager(mapView.context).moveToLocation(
            mapView,
            firstPoint.latitude,
            firstPoint.longitude
        )
    }

    fun showNextPoint(): Boolean {
        if (!isReplaying || currentReplayIndex >= replayPoints.size) {
            return false
        }

        val point = replayPoints[currentReplayIndex]

        routeManager.addPoint(point.latitude, point.longitude)
        markerManager.updateCurrentLocationMarker(point.latitude, point.longitude)

        OSMMapManager(mapView.context).moveToLocation(
            mapView,
            point.latitude,
            point.longitude,
            animate = true
        )

        currentReplayIndex++
        return currentReplayIndex < replayPoints.size
    }

    fun showFullRoute() {
        routeManager.clearRoute()
        routeManager.startNewRoute()

        replayPoints.forEach { point ->
            routeManager.addPoint(point.latitude, point.longitude)
        }

        routeManager.zoomToRoute()
    }

    fun stopReplay() {
        isReplaying = false
        currentReplayIndex = 0
    }
}

class IntegratedMapController(
    private val mapView: MapView,
    context: Context
) {
    val osmManager = OSMMapManager(context)
    val routeManager = RouteDrawingManager(mapView)
    val markerManager = MarkerManager(mapView, context)
    val virtualOverlay = VirtualTokaidoOverlay(mapView, routeManager)
    val replayManager = ReplayManager(mapView, routeManager, markerManager)

    private var myLocationOverlay: MyLocationNewOverlay? = null

    fun initialize() {
        osmManager.setupMapView(mapView)
        myLocationOverlay = osmManager.addMyLocationOverlay(mapView)
    }

    fun startWalkingMode(showVirtualRoute: Boolean = true) {
        routeManager.clearRoute()
        routeManager.startNewRoute()

        if (showVirtualRoute) {
            virtualOverlay.showFullTokaidoRoute()
        }

        myLocationOverlay?.enableFollowLocation()
    }

    fun updateWalkingPosition(
        latitude: Double,
        longitude: Double,
        virtualDistanceKm: Double
    ) {
        routeManager.addPoint(latitude, longitude)
        updateStationMarkers(virtualDistanceKm)
    }

    private fun updateStationMarkers(virtualDistanceKm: Double) {
        val allStations = com.example.tokaidowalk.data.models.TokaidoData.getAllStations()
        val reachedStations = allStations.filter {
            it.distanceFromStart <= virtualDistanceKm
        }

        markerManager.clearAllMarkers()
        markerManager.addStationMarkers(reachedStations)
    }

    fun cleanup() {
        myLocationOverlay?.disableMyLocation()
        routeManager.clearRoute()
        markerManager.clearAllMarkers()
    }
}

fun MapView.setupForTokaido(context: Context): IntegratedMapController {
    val controller = IntegratedMapController(this, context)
    controller.initialize()
    return controller
}