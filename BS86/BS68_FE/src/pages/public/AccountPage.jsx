import { useNavigate } from 'react-router-dom';

export default function AccountPage() {
    const nav = useNavigate();

    return (
        <div style={{ padding: 16 }}>
            <h2>Tài khoản</h2>
            <p>Nếu chưa đăng nhập thì điều hướng sang Auth.</p>

            <button
                type='button'
                onClick={() => nav('/auth')}
                style={{ padding: '10px 14px', borderRadius: 10 }}
            >
                Đi tới đăng nhập
            </button>
        </div>
    );
}
