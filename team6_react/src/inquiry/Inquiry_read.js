import '../App.css';

import React, { useState, useContext, useEffect } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { GlobalContext } from '../components/GlobalContext';
import { getIP } from '../components/Tool';

function Inquiry_Read() {
  const { sw, isAdmin } = useContext(GlobalContext); // 로그인 여부
  const { inquiry_id } = useParams(); // 문의사항 고유번호

  const [data, setData] = useState(null);    // 문의사항 데이터
  const [answer, setAnswer] = useState(null);  //  답변 데이터
  const navigate = useNavigate();
  const loginMemberUuid = sessionStorage.getItem('member_uuid');

  useEffect(() => {
    fetch(`http://${getIP()}:9093/api/inquiry/read/${inquiry_id}`)
      .then(result => result.json())
      .then(data => setData(data))
      .catch(err => {
        alert('문의사항을 불러오지 못했습니다.');
        navigate('/inquiry/my');
      });
    // 답변 불러오기 (별도 fetch)
    fetch(`http://${getIP()}:9093/api/inquiry/answer/${inquiry_id}`)
      .then(res => res.json())
      .then(ans => setAnswer(ans))
      .catch(() => setAnswer(null));
  }, [inquiry_id, navigate]);

  if (!data) {
    return (
      <div className="notice-read-container">
        <div className="loading-container">
          <div className="loading-spinner"></div>
          <p>문의사항을 불러오는 중...</p>
        </div>
      </div>
    );
  }

  // 버튼 핸들러
  const list_all = () => navigate('/inquiry/my');
  const edit_inquiry = () => navigate(`/inquiry/update/${inquiry_id}`);

  return (
    <div className="notice-read-container">
      {/* 헤더 */}
      <div className="read-header">
        <div className="header-content">
          <h2 className="read-title">
            <span className="title-icon">❓</span>
            문의사항
          </h2>
          <div className="breadcrumb">
            <Link to="/inquiry/my" className="breadcrumb-link">문의 내역</Link>
            <span className="breadcrumb-separator">›</span>
            <span className="breadcrumb-current">상세보기</span>
          </div>
        </div>
      </div>

      {/* 본문 */}
      <div className="notice-content-container">
        <div className="notice-header-info">
          <h1 className="notice-title">{data.title || data.inquiry_title}</h1>
          <div className="notice-meta">
            <span className="notice-date">
              <span className="meta-icon">📅</span>
              {data.created_at
                ? (typeof data.created_at === 'string'
                    ? data.created_at.slice(0, 16)
                    : new Date(data.created_at).toISOString().slice(0, 16)
                  )
                : (data.rdate || '')
              }
            </span>
          </div>
        </div>

        <div className="notice-content">
          <div className="content-text">
            {
              (data.content || data.inquiry_content).split('\n').map((line, idx) => (
                <React.Fragment key={idx}>{line}<br /></React.Fragment>
              ))
            }
          </div>
        </div>

        {/* 액션 버튼 */}
        <div className="action-buttons">
          <button
            type="button"
            className="action-btn secondary-btn"
            onClick={list_all}
          >
            <span className="btn-icon">📋</span>
            목록으로
          </button>
          {sw && !isAdmin && String(data.member_uuid) === String(loginMemberUuid) && (
            <button
              type="button"
              className="action-btn primary-btn"
              onClick={edit_inquiry}
            >
              <span className="btn-icon">✏️</span>
              수정하기
            </button>
          )}
        </div>
        {/* 답변이 있으면 보여주기 */}
      {answer && answer.answer && (
        <div className="answer-container" style={{
          background: "#f8fafc",
          borderRadius: "16px",
          margin: "24px 0",
          padding: "24px 32px",
          border: "1px solid #b6e4ff"
        }}>
          <h4 style={{color: "#000000ff", fontWeight: 600, marginBottom: "12px"}}>관리자 답변</h4>
          <div style={{color: "#333", fontSize: "16px", lineHeight: 1.7, whiteSpace: "pre-line"}}>
            {answer.answer}
          </div>
          <div style={{marginTop: 12, color: "#6b7280", fontSize: 13}}>
            답변일: {
              answer.answered_at
                ? (typeof answer.answered_at === 'string'
                      ? answer.answered_at.slice(0, 16)
                      : new Date(answer.answered_at).toISOString().slice(0, 16)
                  )
                : ""
            }
          </div>
        </div>
      )}
      </div>

      {/* 내장 스타일 */}
      <style>
        {`
        .notice-read-container {
          max-width: 900px;
          margin: 0 auto;
          padding: 0 20px;
          font-family: 'Segoe UI', 'Roboto', sans-serif;
        }

        /* 로딩 스타일 */
        .loading-container {
          display: flex;
          flex-direction: column;
          justify-content: center;
          align-items: center;
          min-height: 60vh;
          text-align: center;
        }

        .loading-spinner {
          width: 40px;
          height: 40px;
          border: 4px solid #e5e7eb;
          border-top: 4px solid #5f90fa;
          border-radius: 50%;
          animation: spin 1s linear infinite;
          margin-bottom: 16px;
        }

        @keyframes spin {
          0% { transform: rotate(0deg); }
          100% { transform: rotate(360deg); }
        }

        .loading-container p {
          color: #6b7280;
          font-size: 14px;
          margin: 0;
        }

        /* 헤더 스타일 */
        .read-header {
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

        .read-title {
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

        .breadcrumb {
          display: flex;
          align-items: center;
          gap: 8px;
          font-size: 14px;
        }

        .breadcrumb-link {
          color: #6b7280;
          text-decoration: none;
          padding: 4px 8px;
          border-radius: 6px;
          transition: all 0.2s ease;
        }

        .breadcrumb-link:hover {
          color: #2563eb;
          background: #e8f2ff;
        }

        .breadcrumb-separator {
          color: #9ca3af;
        }

        .breadcrumb-current {
          color: #324a73;
          font-weight: 600;
        }

        /* 공지사항 내용 컨테이너 */
        .notice-content-container {
          background: white;
          border-radius: 16px;
          border: 1px solid #e8f2ff;
          box-shadow: 0 2px 8px rgba(0,0,0,0.07);
          overflow: hidden;
        }

        /* 공지사항 헤더 정보 */
        .notice-header-info {
          padding: 32px 32px 24px 32px;
          border-bottom: 2px solid #f1f5f9;
          background: linear-gradient(90deg, #fefefe 60%, #f8fafc 100%);
        }

        .notice-title {
          color: #1e293b;
          font-size: 26px;
          font-weight: 700;
          margin: 0 0 16px 0;
          line-height: 1.3;
        }

        .notice-meta {
          display: flex;
          align-items: center;
          gap: 16px;
        }

        .notice-date {
          display: flex;
          align-items: center;
          gap: 8px;
          color: #64748b;
          font-size: 14px;
          font-weight: 500;
        }

        .meta-icon {
          font-size: 16px;
        }

        /* 공지사항 내용 */
        .notice-content {
          padding: 32px;
        }

        .content-text {
          color: #374151;
          font-size: 16px;
          line-height: 1.8;
          text-align: left;
          word-break: break-word;
          white-space: pre-wrap;
        }

        /* 액션 버튼 스타일 */
        .action-buttons {
          padding: 24px 32px 32px 32px;
          display: flex;
          gap: 12px;
          justify-content: center;
          border-top: 2px solid #f1f5f9;
          background: #fafbfc;
          flex-wrap: wrap;
        }

        .action-btn {
          display: flex;
          align-items: center;
          gap: 8px;
          padding: 12px 20px;
          border: none;
          border-radius: 12px;
          font-size: 14px;
          font-weight: 600;
          cursor: pointer;
          transition: all 0.2s ease;
          text-decoration: none;
          font-family: inherit;
        }

        .btn-icon {
          font-size: 16px;
        }

        .primary-btn {
          background: linear-gradient(90deg, #5f90fa 60%, #67e8f9 100%);
          color: white;
          box-shadow: 0 2px 8px rgba(95,144,250,0.3);
        }

        .primary-btn:hover {
          background: linear-gradient(90deg, #2563eb 70%, #06b6d4 100%);
          transform: translateY(-1px);
          box-shadow: 0 4px 12px rgba(95,144,250,0.4);
        }

        .secondary-btn {
          background: #f3f4f6;
          color: #374151;
          border: 2px solid #e5e7eb;
        }

        .secondary-btn:hover {
          background: #e5e7eb;
          color: #1f2937;
          transform: translateY(-1px);
        }

        /* 반응형 디자인 */
        @media (max-width: 768px) {
          .notice-read-container {
            padding: 0 16px;
          }

          .read-header {
            padding: 20px;
          }

          .header-content {
            flex-direction: column;
            align-items: flex-start;
          }

          .read-title {
            font-size: 20px;
          }

          .notice-header-info {
            padding: 24px 20px 20px 20px;
          }

          .notice-title {
            font-size: 22px;
          }

          .notice-content {
            padding: 24px 20px;
          }

          .content-text {
            font-size: 15px;
          }

          .action-buttons {
            padding: 20px;
            flex-direction: column;
          }

          .action-btn {
            justify-content: center;
            width: 100%;
          }
        }

        @media (max-width: 480px) {
          .breadcrumb {
            font-size: 12px;
          }

          .notice-title {
            font-size: 20px;
          }

          .content-text {
            font-size: 14px;
            line-height: 1.7;
          }

          .btn-icon {
            font-size: 14px;
          }
        }
        `}
      </style>
    </div>
  )
}

export default Inquiry_Read;