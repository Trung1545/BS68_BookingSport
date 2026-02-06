import { useEffect, useState } from 'react';
import adminOwnersApi from '../../api/adminOwnersApi';

export default function AdminOwnerApprovalPage() {
    const [items, setItems] = useState([]);
    const [loading, setLoading] = useState(true);
    const [err, setErr] = useState('');

    const load = async () => {
        setLoading(true);
        setErr('');
        try {
            const data = await adminOwnersApi.getPending();
            setItems(data);
        } catch (e) {
            const status = e?.response?.status;
            const msg = e?.response?.data?.message || e?.message;
            setErr(`Load failed. Status=${status}. ${msg}`);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        load();
    }, []);

    const onApprove = async (verificationId) => {
        if (!confirm('Duyệt owner này?')) return;
        try {
            await adminOwnersApi.approve(verificationId);
            setItems((prev) =>
                prev.filter((x) => x.verificationId !== verificationId)
            );
        } catch (e) {
            alert(e?.response?.data?.message || e?.message);
        }
    };

    const onReject = async (verificationId) => {
        if (!confirm('Từ chối owner này?')) return;
        try {
            await adminOwnersApi.reject(verificationId);
            setItems((prev) =>
                prev.filter((x) => x.verificationId !== verificationId)
            );
        } catch (e) {
            alert(e?.response?.data?.message || e?.message);
        }
    };

    return (
        <div style={{ padding: 16 }}>
            <h2>Admin – Duyệt Owner</h2>

            <div style={{ margin: '12px 0', display: 'flex', gap: 8 }}>
                <button onClick={load} disabled={loading}>
                    Reload
                </button>
            </div>

            {err && (
                <div style={{ color: 'crimson', marginBottom: 12 }}>{err}</div>
            )}
            {loading && <div>Loading...</div>}

            {!loading && items.length === 0 && (
                <div>Không có owner chờ duyệt.</div>
            )}

            {!loading && items.length > 0 && (
                <div style={{ overflowX: 'auto' }}>
                    <table
                        border='1'
                        cellPadding='8'
                        style={{ borderCollapse: 'collapse', width: '100%' }}
                    >
                        <thead>
                            <tr>
                                <th>VerificationId</th>
                                <th>Email</th>
                                <th>ID Card</th>
                                <th>License URL</th>
                                <th>Verification</th>
                                <th>UserStatus</th>
                                <th>Action</th>
                            </tr>
                        </thead>

                        <tbody>
                            {items.map((x) => (
                                <tr key={x.verificationId}>
                                    <td>{x.verificationId}</td>
                                    <td>{x.email}</td>
                                    <td>{x.idCardNumber}</td>
                                    <td
                                        style={{
                                            maxWidth: 360,
                                            wordBreak: 'break-word'
                                        }}
                                    >
                                        {x.businessLicenseUrl}
                                    </td>
                                    <td>{x.verificationStatus}</td>
                                    <td>{x.userStatus}</td>
                                    <td style={{ display: 'flex', gap: 8 }}>
                                        <button
                                            onClick={() =>
                                                onApprove(x.verificationId)
                                            }
                                        >
                                            Approve
                                        </button>
                                        <button
                                            onClick={() =>
                                                onReject(x.verificationId)
                                            }
                                        >
                                            Reject
                                        </button>
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>
            )}
        </div>
    );
}
