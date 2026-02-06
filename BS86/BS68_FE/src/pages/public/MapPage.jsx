// public_fe/src/pages/public/MapPage.jsx
import React, { useEffect, useMemo, useState } from 'react';
import FieldMap from '../../components/map/FieldMap';
import { fieldsApi } from '../../api/fieldsApi';
import s from './MapPage.module.scss';

const sportChips = [
    { key: 'pickleball', label: 'Sân pickleball', icon: '🏓' },
    { key: 'badminton', label: 'Sân cầu lông', icon: '🏸' },
    { key: 'football', label: 'Sân bóng đá', icon: '⚽' },
    { key: 'tennis', label: 'Sân tennis', icon: '🎾' },
    { key: 'volleyball', label: 'Sân bóng chuyền', icon: '🏐' }
];

function useDebounce(value, delay = 300) {
    const [debounced, setDebounced] = useState(value);
    useEffect(() => {
        const t = setTimeout(() => setDebounced(value), delay);
        return () => clearTimeout(t);
    }, [value, delay]);
    return debounced;
}

export default function MapPage() {
    const [sportType, setSportType] = useState('pickleball');
    const [panelOpen, setPanelOpen] = useState(true);

    const [bounds, setBounds] = useState(null);
    const debouncedBounds = useDebounce(bounds, 250);

    const [markers, setMarkers] = useState([]);
    const [loading, setLoading] = useState(false);

    const canFetch = useMemo(() => {
        return (
            debouncedBounds &&
            typeof debouncedBounds.minLat === 'number' &&
            typeof debouncedBounds.minLng === 'number' &&
            typeof debouncedBounds.maxLat === 'number' &&
            typeof debouncedBounds.maxLng === 'number'
        );
    }, [debouncedBounds]);

    useEffect(() => {
        if (!canFetch) return;

        let cancelled = false;

        (async () => {
            try {
                setLoading(true);

                const data = await fieldsApi.getMapMarkers({
                    ...debouncedBounds,
                    type: sportType?.toUpperCase()
                });

                if (cancelled) return;
                setMarkers(Array.isArray(data) ? data : []);
            } catch (e) {
                if (!cancelled) setMarkers([]);
                console.error(e);
            } finally {
                if (!cancelled) setLoading(false);
            }
        })();

        return () => {
            cancelled = true;
        };
    }, [canFetch, debouncedBounds, sportType]);

    return (
        <div className={s.mapShell}>
            {/* Map full screen */}
            <div className={s.mapCanvas}>
                <FieldMap markers={markers} onBoundsChange={setBounds} />
            </div>

            {/* Left panel */}
            <div className={`${s.leftPanel} ${panelOpen ? '' : s.closed}`}>
                <div className={s.panelHeader}>
                    <button
                        className={s.iconBtn}
                        onClick={() => setPanelOpen(false)}
                        aria-label='Quay lại'
                        type='button'
                    >
                        <svg
                            width='20'
                            height='20'
                            viewBox='0 0 24 24'
                            fill='none'
                        >
                            <path
                                d='M15 18l-6-6 6-6'
                                stroke='currentColor'
                                strokeWidth='2'
                                strokeLinecap='round'
                                strokeLinejoin='round'
                            />
                        </svg>
                    </button>

                    <div className={s.searchPill}>
                        <svg
                            className={s.searchIcon}
                            width='18'
                            height='18'
                            viewBox='0 0 24 24'
                            fill='none'
                            aria-hidden='true'
                        >
                            <path
                                d='M21 21l-4.3-4.3'
                                stroke='currentColor'
                                strokeWidth='2'
                                strokeLinecap='round'
                            />
                            <path
                                d='M10.5 18a7.5 7.5 0 1 1 0-15 7.5 7.5 0 0 1 0 15Z'
                                stroke='currentColor'
                                strokeWidth='2'
                            />
                        </svg>

                        <input
                            className={s.searchInput}
                            placeholder='Tìm kiếm sân quanh đây.'
                        />
                    </div>

                    <button
                        className={s.iconBtn}
                        onClick={() => {}}
                        aria-label='Xoá'
                        type='button'
                    >
                        <svg
                            width='18'
                            height='18'
                            viewBox='0 0 24 24'
                            fill='none'
                        >
                            <path
                                d='M18 6L6 18'
                                stroke='currentColor'
                                strokeWidth='2'
                                strokeLinecap='round'
                            />
                            <path
                                d='M6 6l12 12'
                                stroke='currentColor'
                                strokeWidth='2'
                                strokeLinecap='round'
                            />
                        </svg>
                    </button>
                </div>

                <div className={s.panelBody}>
                    {loading && (
                        <div className={s.loadingRow}>
                            <span className={s.spinner} />
                            <span>Đang tải sân…</span>
                        </div>
                    )}

                    {!loading && markers.length === 0 && (
                        <div className={s.emptyStateCard}>
                            <div className={s.emptyStateHeader}>
                                <div
                                    className={s.emptyStateIcon}
                                    aria-hidden='true'
                                >
                                    <svg
                                        width='22'
                                        height='22'
                                        viewBox='0 0 24 24'
                                        fill='none'
                                    >
                                        <circle
                                            cx='11'
                                            cy='11'
                                            r='7'
                                            stroke='currentColor'
                                            strokeWidth='2'
                                        />
                                        <line
                                            x1='20'
                                            y1='20'
                                            x2='16.5'
                                            y2='16.5'
                                            stroke='currentColor'
                                            strokeWidth='2'
                                            strokeLinecap='round'
                                        />
                                    </svg>
                                </div>

                                <div>
                                    <div className={s.emptyTitle}>
                                        Không có sân trong khu vực này
                                    </div>
                                    <div className={s.emptyDesc}>
                                        Hãy kéo bản đồ sang khu vực khác hoặc
                                        zoom out để tìm thêm sân.
                                    </div>
                                </div>
                            </div>

                            <div className={s.emptyActions}>
                                <button
                                    className={s.ghostBtn}
                                    onClick={() => {}}
                                    type='button'
                                >
                                    Zoom out
                                </button>
                                <button
                                    className={s.primaryBtn}
                                    onClick={() => {}}
                                    type='button'
                                >
                                    Dùng vị trí của tôi
                                </button>
                            </div>
                        </div>
                    )}

                    {!loading && markers.length > 0 && (
                        <div className={s.resultsList}>
                            {markers.map((m) => (
                                <div key={m.id} className={s.resultItem}>
                                    <div className={s.resultRow}>
                                        <div
                                            className={s.resultIcon}
                                            aria-hidden='true'
                                        >
                                            📍
                                        </div>

                                        <div className={s.resultMain}>
                                            <div className={s.resultTitle}>
                                                {m.name ?? 'Sân'}
                                            </div>
                                            <div className={s.resultSub}>
                                                {m.address_text ??
                                                    m.address ??
                                                    `${m.latitude}, ${m.longitude}`}
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            ))}
                        </div>
                    )}
                </div>
            </div>

            {/* Reopen panel */}
            {!panelOpen && (
                <button
                    className={s.reopenBtn}
                    onClick={() => setPanelOpen(true)}
                    type='button'
                >
                    ☰
                </button>
            )}

            {/* Chips */}
            <div className={s.chipRow}>
                {sportChips.map((c) => {
                    const active = sportType === c.key;
                    return (
                        <button
                            key={c.key}
                            className={`${s.chip} ${active ? s.chipActive : ''}`}
                            onClick={() => setSportType(c.key)}
                            type='button'
                        >
                            <span
                                className={`${s.chipIcon} ${active ? s.chipIconActive : ''}`}
                                aria-hidden='true'
                            >
                                {c.icon}
                            </span>
                            <span className={s.chipText}>{c.label}</span>
                        </button>
                    );
                })}
            </div>

            {/* FABs */}
            <div className={s.fabStack}>
                <button className={s.fab} type='button'>
                    ≡
                </button>
                <button className={s.fab} type='button'>
                    ⌖
                </button>
            </div>
        </div>
    );
}
