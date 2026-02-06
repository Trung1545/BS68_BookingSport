import { Routes, Route, Navigate } from 'react-router-dom';
import AppLayout from './components/layout/AppLayout';
import MapPage from './pages/public/MapPage';
import HomePage from './pages/public/HomePage';
import AuthPage from './pages/auth/AuthPage';
import CreateFieldPage from './pages/owner/CreateFieldPage';

const ExplorePage = () => <div style={{ padding: 16 }}>Khám phá</div>;
const HotPage = () => <div style={{ padding: 16 }}>Nổi bật</div>;
const AccountPage = () => <div style={{ padding: 16 }}>Tài khoản</div>;

export default function App() {
    return (
        <Routes>
            {/* TẤT CẢ TRANG BỌC BỞI LAYOUT => FOOTER HIỆN */}
            <Route element={<AppLayout />}>
                <Route path='/' element={<Navigate to='/home' />} />
                <Route path='/home' element={<HomePage />} />
                <Route path='/map' element={<MapPage />} />
                <Route path='/explore' element={<ExplorePage />} />
                <Route path='/hot' element={<HotPage />} />
                <Route path='/account' element={<AccountPage />} />
                <Route
                    path='/owner/create-field'
                    element={<CreateFieldPage />}
                />
                <Route
                    path='/admin/fields-approval'
                    element={<AdminFieldApprovalPage />}
                />
                <Route
                    path='/admin/owners-approval'
                    element={<AdminOwnerApprovalPage />}
                />
            </Route>

            {/* Trang auth (Layout tự ẩn footer bằng hideFooter) */}
            <Route path='/auth' element={<AuthPage />} />
        </Routes>
    );
}
