// public_fe/src/components/map/FieldMap.jsx
import React, { useEffect } from 'react';
import {
    MapContainer,
    Marker,
    Popup,
    TileLayer,
    useMap,
    useMapEvents
} from 'react-leaflet';
import 'leaflet/dist/leaflet.css';
import L from 'leaflet';

/**
 * Fix icon marker cho Leaflet + Vite (thường bị mất icon)
 */
delete L.Icon.Default.prototype._getIconUrl;
L.Icon.Default.mergeOptions({
    iconRetinaUrl:
        'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon-2x.png',
    iconUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon.png',
    shadowUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-shadow.png'
});

function FixLeafletResize() {
    const map = useMap();
    useEffect(() => {
        const t = setTimeout(() => map.invalidateSize(), 0);
        return () => clearTimeout(t);
    }, [map]);
    return null;
}

function BoundsWatcher({ onBoundsChange = () => {} }) {
    const map = useMap();

    const pushBounds = () => {
        if (typeof onBoundsChange !== 'function') return;
        const b = map.getBounds();
        onBoundsChange({
            minLat: b.getSouth(),
            minLng: b.getWest(),
            maxLat: b.getNorth(),
            maxLng: b.getEast()
        });
    };

    // ✅ gọi ngay khi mount để fetch lần đầu
    useEffect(() => {
        pushBounds();
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, []);

    useMapEvents({
        moveend: () => pushBounds(),
        zoomend: () => pushBounds()
    });

    return null;
}

export default function FieldMap({
    markers = [],
    onBoundsChange = () => {},
    defaultCenter = [10.7769, 106.7009], // HCM
    defaultZoom = 13,
    onSelect // optional: click marker
}) {
    return (
        <MapContainer
            center={defaultCenter}
            zoom={defaultZoom}
            style={{ height: '100%', width: '100%' }}
            scrollWheelZoom
        >
            <FixLeafletResize />

            <TileLayer
                attribution='&copy; OpenStreetMap contributors'
                url='https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png'
            />

            <BoundsWatcher onBoundsChange={onBoundsChange} />

            {markers.map(m => {
                const lat = Number(m.latitude ?? m.lat);
                const lng = Number(m.longitude ?? m.lng);
                if (Number.isNaN(lat) || Number.isNaN(lng)) return null;

                return (
                    <Marker
                        key={m.id ?? `${lat}-${lng}`}
                        position={[lat, lng]}
                        eventHandlers={{ click: () => onSelect?.(m) }}
                    >
                        <Popup>
                            <div style={{ minWidth: 200 }}>
                                <div style={{ fontWeight: 800 }}>
                                    {m.name ?? 'Sân'}
                                </div>
                                <div style={{ fontSize: 12, opacity: 0.75 }}>
                                    {m.address_text ??
                                        m.address ??
                                        `${lat}, ${lng}`}
                                </div>
                                {m.type && (
                                    <div style={{ marginTop: 6 }}>
                                        Type: {m.type}
                                    </div>
                                )}
                            </div>
                        </Popup>
                    </Marker>
                );
            })}
        </MapContainer>
    );
}
