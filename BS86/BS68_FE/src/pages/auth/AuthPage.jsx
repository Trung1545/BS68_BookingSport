import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import './Auth.css';
import { authApi } from '../../api/authApi';

export default function AuthPage() {
    const navigate = useNavigate();
    const [mode, setMode] = useState('login'); // login | register

    const [fullName, setFullName] = useState('');
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');

    const [showPass, setShowPass] = useState(false);
    const [remember, setRemember] = useState(true);

    const [loading, setLoading] = useState(false);
    const [msg, setMsg] = useState(null); // { type: 'ok'|'error', text: '' }

    const validateEmail = v => /\S+@\S+\.\S+/.test(v);

    const onSubmit = async e => {
        e.preventDefault();
        setMsg(null);

        if (mode === 'register' && (!fullName || fullName.trim().length < 2)) {
            setMsg({ type: 'error', text: 'Vui lòng nhập họ tên.' });
            return;
        }
        if (!validateEmail(email)) {
            setMsg({ type: 'error', text: 'Email không hợp lệ.' });
            return;
        }
        if (!password || password.length < 6) {
            setMsg({ type: 'error', text: 'Mật khẩu tối thiểu 6 ký tự.' });
            return;
        }

        setLoading(true);
        try {
            if (mode === 'login') {
                const res = await authApi.login({ email, password });
                const token = res?.token ?? res?.data?.token;
                if (!token) throw new Error('Không nhận được token từ server');

                if (remember) localStorage.setItem('token', token);
                else sessionStorage.setItem('token', token);

                navigate('/home', { replace: true });
            } else {
                const res = await authApi.registerOwner({
                    fullName,
                    email,
                    password
                });
                setMsg({
                    type: 'ok',
                    text:
                        res?.message ||
                        'Đăng ký thành công. (Owner có thể cần được duyệt)'
                });
                setMode('login');
            }
        } catch (err) {
            const text =
                err?.response?.data?.message ||
                err?.response?.data?.error ||
                err?.message ||
                'Thao tác thất bại.';
            setMsg({ type: 'error', text });
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className='authPage'>
            <div className='authCard'>
                <div className='authHeader'>
                    <div>
                        <h1>
                            {mode === 'login' ? 'Đăng nhập' : 'Đăng ký chủ sân'}
                        </h1>
                        <p>
                            {mode === 'login'
                                ? 'Nhập email & mật khẩu để vào hệ thống.'
                                : 'Tạo tài khoản Owner để đăng ký sân.'}
                        </p>
                    </div>

                    <div className='authTabs'>
                        <button
                            type='button'
                            className={`tabBtn ${mode === 'login' ? 'active' : ''}`}
                            onClick={() => setMode('login')}
                        >
                            Login
                        </button>
                        <button
                            type='button'
                            className={`tabBtn ${mode === 'register' ? 'active' : ''}`}
                            onClick={() => setMode('register')}
                        >
                            Register
                        </button>
                    </div>
                </div>

                {msg && <div className={`alert ${msg.type}`}>{msg.text}</div>}

                <form className='form' onSubmit={onSubmit}>
                    {mode === 'register' && (
                        <div className='fieldRow'>
                            <div className='labelRow'>
                                <label>Họ và tên</label>
                                <span className='helper'>Tên hiển thị</span>
                            </div>
                            <input
                                className='input'
                                placeholder='Owner Test'
                                value={fullName}
                                onChange={e => setFullName(e.target.value)}
                            />
                        </div>
                    )}

                    <div className='fieldRow'>
                        <div className='labelRow'>
                            <label>Email</label>
                            <span className='helper'>owner@test.com</span>
                        </div>
                        <input
                            className='input'
                            placeholder='Email'
                            value={email}
                            onChange={e => setEmail(e.target.value)}
                        />
                    </div>

                    <div className='fieldRow'>
                        <div className='labelRow'>
                            <label>Mật khẩu</label>
                            <span className='helper'>Tối thiểu 6 ký tự</span>
                        </div>

                        <div className='passRow'>
                            <input
                                className='input'
                                placeholder='••••••••'
                                type={showPass ? 'text' : 'password'}
                                value={password}
                                onChange={e => setPassword(e.target.value)}
                            />
                            <button
                                type='button'
                                className='iconSquare'
                                onClick={() => setShowPass(v => !v)}
                                aria-label='toggle password'
                            >
                                {showPass ? '🙈' : '👁️'}
                            </button>
                        </div>
                    </div>

                    {mode === 'login' && (
                        <div className='actionsRow'>
                            <label className='checkbox'>
                                <input
                                    type='checkbox'
                                    checked={remember}
                                    onChange={e =>
                                        setRemember(e.target.checked)
                                    }
                                />
                                Ghi nhớ đăng nhập
                            </label>

                            <button
                                type='button'
                                className='linkBtn'
                                onClick={() =>
                                    setMsg({
                                        type: 'ok',
                                        text: 'Tip: làm quên mật khẩu sau 😄'
                                    })
                                }
                            >
                                Quên mật khẩu?
                            </button>
                        </div>
                    )}

                    <button
                        className='primaryBtn'
                        disabled={loading}
                        type='submit'
                    >
                        {loading
                            ? 'Đang xử lý…'
                            : mode === 'login'
                              ? 'Đăng nhập'
                              : 'Đăng ký'}
                    </button>
                </form>
            </div>
        </div>
    );
}
