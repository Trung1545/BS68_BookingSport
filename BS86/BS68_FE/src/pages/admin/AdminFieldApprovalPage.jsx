import { useEffect, useState } from 'react';
import api from '../../api/adminFieldsApi';

export default function AdminFieldApprovalPage() {
    const [items, setItems] = useState([]);
    const [err, setErr] = useState('');

    const load = async () => {
        setErr('');
        try {
            const res = await api.getPending();
            setItems(res.data || []);
        } catch (e) {
            setErr(e?.response?.data?.message || e?.message);
        }
    };

    useEffect(() => {
        load();
    }, []);

    const approve = async (id) => {
        await api.approve(id);
        setItems((prev) => prev.filter((x) => x.id !== id));
    };

    const reject = async (id) => {
        await api.reject(id);
        setItems((prev) => prev.filter((x) => x.id !== id));
    };

    return (
        <div style={{ padding: 16 }}>
            <h2>Duyệt sân</h2>
            {err && <div style={{ color: 'crimson' }}>{err}</div>}
            <button onClick={load}>Reload</button>

            <table
                border='1'
                cellPadding='8'
                style={{ width: '100%', marginTop: 12 }}
            >
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Tên</th>
                        <th>Địa chỉ</th>
                        <th>Lat</th>
                        <th>Lng</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                    {items.map((x) => (
                        <tr key={x.id}>
                            <td>{x.id}</td>
                            <td>{x.name}</td>
                            <td>{x.address}</td>
                            <td>{x.latitude}</td>
                            <td>{x.longitude}</td>
                            <td>
                                <button onClick={() => approve(x.id)}>
                                    Approve
                                </button>
                                <button
                                    onClick={() => reject(x.id)}
                                    style={{ marginLeft: 8 }}
                                >
                                    Reject
                                </button>
                            </td>
                        </tr>
                    ))}
                </tbody>
            </table>
        </div>
    );
}
