import React from 'react';
import { Outlet } from 'react-router-dom';
import BottomNav from '../nav/BottomNav';
import s from './AppLayout.module.scss';

export default function AppLayout() {
    return (
        <div className={s.shell}>
            {/* Nội dung trang */}
            <main className={s.main}>
                <Outlet />
            </main>

            {/* Footer cố định */}
            <BottomNav />
        </div>
    );
}
