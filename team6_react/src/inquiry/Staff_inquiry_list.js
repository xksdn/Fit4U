import '../App.css';
import React, { useState, useEffect, useRef, useContext } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { GlobalContext } from '../components/GlobalContext';
import { toast } from 'react-toastify';
import { getIP } from '../components/Tool';
import UpdateImg from './images/update.png'; // 수정, /src/notice/images/update.png
import DeleteImg from './images/delete.png'; // 삭제, /src/notice/images/delete.png

function Staff_inquiry_list() {
  const [data, setData] = useState([]);
  const navigate = useNavigate();
  const alerted = useRef(false);
  const { sw, isAdmin } = useContext(GlobalContext);

  useEffect(() => {
    // 로그인 여부 체크 (예시: sessionStorage의 member_uuid가 없으면 로그인 안된 상태)
    
    // 관리자만 접근 허용
    if (!sw || !isAdmin) {
      if (!alerted.current) {
        toast.info('관리자만 접근 가능합니다!');
        alerted.current = true;
      }
      navigate('/login'); // 관리자 로그인 페이지로 이동
      return;
    }


    // 로그인 되어 있으면 리스트 조회
    fetch('http://'+getIP()+`:9093/api/inquiry/allInquiry`, {
      method: 'GET'
    })
      .then(res => res.json())
      .then(result => setData(result))
      .catch(err => console.error(err));
  }, [navigate, sw, isAdmin]);

  return (
    <div className="notice-container">
      <div className="notice-header">
        <div className="header-content">
          <h2 className="notice-title">
            <span className="title-icon">❓</span>
            전체 문의 내역
          </h2>
        </div>
      </div>
      <div className="notice-list">
        {data && data.length > 0 ? (
          data.map((item, index) => (
            <div key={item.inquiry_id} className="notice-item">
              <div className="notice-content">
                <Link to={`/inquiry/read/${item.inquiry_id}`} className="notice-link">
                  <div className="notice-main">
                    <h3 className="notice-item-title">{item.title}</h3>
                    <div className="notice-meta">
                      <span className="notice-date">
                        {item.created_at
                          ? (typeof item.created_at === 'string'
                              ? item.created_at.slice(0, 10)
                              : new Date(item.created_at).toISOString().slice(0, 10)
                            )
                          : ''}
                      </span>
                      <span className="notice-count">{item.status}</span>
                      <span className="notice-count">{item.category}</span>
                      <span className="member-nickname">{item.nickname}</span>
                    </div>
                  </div>
                </Link>
                {sw === true && (
                  <div className="notice-actions">
                    <Link to={`/inquiry/delete/${item.inquiry_id}`} className="action-btn delete-btn">
                      <img src={DeleteImg} alt="삭제" />
                      <span>삭제</span>
                    </Link>
                  </div>
                )}
                <Link to={`/inquiry/answer/${item.inquiry_id}`} className="action-btn update-btn">
                  <span>답변</span>
                </Link>


              </div>
            </div>
          ))
        ) : (
          <div className="no-notices">
            <div className="no-notices-icon">📋</div>
            <p>등록된 문의가 없습니다.</p>
          </div>
        )}
      </div>

      {/* 내장 스타일 */}
      <style>
        {`
        .notice-container {
          max-width: 900px;
          margin: 0 auto;
          padding: 0 20px;
          font-family: 'Segoe UI', 'Roboto', sans-serif;
        }

        .notice-header {
          background: linear-gradient(90deg, #fafbfc 60%, #e4f0ff 100%);
          border-radius: 16px;
          padding: 24px 28px;
          margin-bottom: 24px;
          box-shadow: 0 2px 8px rgba(0,0,0,0.07);
        }

        .header-content {
          display: flex;
          justify-content: space-between;
          align-items: center;
          flex-wrap: wrap;
          gap: 16px;
        }

        .notice-title {
          color: #324a73;
          font-size: 24px;
          font-weight: 700;
          margin: 0;
          display: flex;
          align-items: center;
          gap: 12px;
        }

        .title-icon {
          font-size: 28px;
        }

        .create-btn {
          background: linear-gradient(90deg, #5f90fa 60%, #67e8f9 100%);
          color: white;
          text-decoration: none;
          padding: 12px 20px;
          border-radius: 12px;
          font-weight: 600;
          display: flex;
          align-items: center;
          gap: 8px;
          transition: all 0.2s ease;
          box-shadow: 0 2px 8px rgba(95,144,250,0.3);
        }

        .create-btn:hover {
          background: linear-gradient(90deg, #2563eb 70%, #06b6d4 100%);
          transform: translateY(-1px);
          box-shadow: 0 4px 12px rgba(95,144,250,0.4);
          color: white;
        }

        .btn-icon {
          font-size: 16px;
        }

        .notice-list {
          display: flex;
          flex-direction: column;
          gap: 12px;
        }

        .notice-item {
          background: white;
          border-radius: 12px;
          border: 1px solid #e8f2ff;
          overflow: hidden;
          transition: all 0.2s ease;
        }

        .notice-item:hover {
          box-shadow: 0 4px 16px rgba(0,0,0,0.08);
          border-color: #d1e7ff;
          transform: translateY(-1px);
        }

        .notice-content {
          display: flex;
          justify-content: space-between;
          align-items: center;
          padding: 20px 24px;
        }

        .notice-link {
          text-decoration: none;
          color: inherit;
          flex: 1;
          display: block;
        }

        .notice-main {
          display: flex;
          flex-direction: column;
          gap: 8px;
        }

        .notice-item-title {
          color: #1f2937;
          font-size: 16px;
          font-weight: 600;
          margin: 0;
          line-height: 1.4;
          transition: color 0.2s ease;
        }

        .notice-link:hover .notice-item-title {
          color: #2563eb;
        }

        .notice-meta {
          display: flex;
          gap: 16px;
          align-items: center;
        }

        .notice-date {
          color: #6b7280;
          font-size: 14px;
          font-weight: 500;
        }

        .notice-count {
          color: #9ca3af;
          font-size: 13px;
          background: #f3f4f6;
          padding: 2px 8px;
          border-radius: 12px;
        }

        .notice-actions {
          display: flex;
          gap: 8px;
          align-items: center;
        }

        .action-btn {
          display: flex;
          align-items: center;
          gap: 4px;
          padding: 6px 10px;
          border-radius: 8px;
          text-decoration: none;
          font-size: 12px;
          font-weight: 500;
          transition: all 0.2s ease;
        }

        .action-btn img {
          width: 14px;
          height: 14px;
        }

        .update-btn {
          color: #059669;
          background: #ecfdf5;
          border: 1px solid #d1fae5;
        }

        .update-btn:hover {
          background: #d1fae5;
          color: #047857;
        }

        .delete-btn {
          color: #dc2626;
          background: #fef2f2;
          border: 1px solid #fecaca;
        }

        .delete-btn:hover {
          background: #fecaca;
          color: #b91c1c;
        }

        .no-notices {
          text-align: center;
          padding: 60px 20px;
          color: #6b7280;
        }

        .no-notices-icon {
          font-size: 48px;
          margin-bottom: 16px;
        }

        .no-notices p {
          font-size: 16px;
          margin: 0;
        }

        .member-nickname {
          background: linear-gradient(90deg, #dbeafe 50%, #f0f9ff 100%);
          color: #2563eb;
          font-size: 13px;
          font-weight: 700;
          padding: 4px 14px;
          border-radius: 20px;
          box-shadow: 0 1px 4px rgba(37,99,235,0.09);
          border: 1px solid #e0eaff;
          margin-left: 14px;
          min-width: 70px;
          text-align: center;
          letter-spacing: 0.04em;
        }

        @media (max-width: 768px) {
          .notice-container {
            padding: 0 16px;
          }

          .notice-header {
            padding: 20px;
          }

          .header-content {
            flex-direction: column;
            align-items: flex-start;
          }

          .notice-title {
            font-size: 20px;
          }

          .notice-content {
            flex-direction: column;
            align-items: flex-start;
            gap: 16px;
            padding: 16px 20px;
          }

          .notice-actions {
            align-self: stretch;
            justify-content: flex-end;
          }

          .create-btn {
            padding: 10px 16px;
            font-size: 14px;
          }
        }

        @media (max-width: 480px) {
          .notice-meta {
            flex-direction: column;
            align-items: flex-start;
            gap: 4px;
          }

          .action-btn span {
            display: none;
          }

          .action-btn {
            padding: 8px;
            min-width: 32px;
            justify-content: center;
          }
        }
        `}
      </style>
    </div>
  );
}
export default Staff_inquiry_list;
