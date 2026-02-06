import React from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import './BottomNav.css';

const tabs = [
    { key: 'home', label: 'Trang chủ', icon: '🏠', path: '/home' },
    { key: 'map', label: 'Bản đồ', icon: '🗺️', path: '/map' },
    { key: 'explore', label: 'Khám phá', icon: '🧾', path: '/explore' },
    { key: 'hot', label: 'Nổi bật', icon: '🔥', path: '/hot' },
    { key: 'account', label: 'Tài khoản', icon: '👤', path: '/account' }
];

export default function BottomNav() {
    const nav = useNavigate();
    const { pathname } = useLocation();

    // active theo path
    const activeKey =
        tabs.find(t => pathname.startsWith(t.path))?.key || 'home';

    return (
        <div className='bottomNav'>
            {tabs.map(t => (
                <button
                    key={t.key}
                    className={`navItem ${activeKey === t.key ? 'active' : ''}`}
                    onClick={() => nav(t.path)}
                >
                    <div className='navIcon'>{t.icon}</div>
                    <div className='navLabel'>{t.label}</div>
                </button>
            ))}
        </div>
    );
}
