import '../App.css';

import React, { useState, useContext, useEffect } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { GlobalContext } from '../components/GlobalContext';
import { getIP } from '../components/Tool';

function Inquiry_answer() {
  const { sw, isAdmin } = useContext(GlobalContext);
  const { inquiry_id } = useParams();
  const [data, setData] = useState(null); // 문의 정보
  const [answer, setAnswer] = useState('');
  const navigate = useNavigate();

  // 문의 정보 불러오기
  useEffect(() => {
    fetch(`http://${getIP()}:9093/api/inquiry/read/${inquiry_id}`)
      .then(res => res.json())
      .then(result => setData(result))
      .catch(err => {
        alert('문의 정보를 불러오는 데 실패했습니다.');
        navigate('/inquiry/staff');
      });
  }, [inquiry_id, navigate]);

  // 답변 등록 처리
  const sendAnswer = (e) => {
    e.preventDefault();
    const staff_uuid = sessionStorage.getItem('staff_uuid'); // 관리자 ID

    fetch(`http://${getIP()}:9093/api/inquiry/answer_create`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        inquiry_id,
        staff_uuid,
        answer
      })
    })
      .then(res => {
        if (res.ok) {
          alert('답변이 등록되었습니다.');
          navigate('/inquiry/list_all');
        } else {
          alert('답변 등록 실패');
        }
      });
  };

  const list_all = () => navigate('/inquiry/list_all');

  if (!data) return null;

  return (
    <div className="notice-update-container">
      {/* 관리자 인증 */}
      {sw === false || !isAdmin ? (
        <div className="access-denied">
          <div className="access-denied-content">
            <div className="access-denied-icon">🔒</div>
            <h3>관리자만 접근 가능합니다</h3>
            <p>답변 작성은 관리자만 할 수 있습니다.</p>
            <Link to="/login" className="login-btn">
              로그인
            </Link>
          </div>
        </div>
      ) : (
        <>
          {/* 헤더 */}
          <div className="update-header">
            <div className="header-content">
              <h2 className="update-title">
                <span className="title-icon">📝</span>
                문의 답변 등록
              </h2>
              <div className="breadcrumb">
                <Link to="/inquiry/staff" className="breadcrumb-link">전체 문의</Link>
                <span className="breadcrumb-separator"></span>
                <span className="breadcrumb-current">답변</span>
              </div>
            </div>
          </div>
          {/* 문의 정보 간단 출력 */}
          <div className="form-container">
            <form onSubmit={sendAnswer} className="update-form">
              <div className="form-group">
                <label className="form-label">문의 제목</label>
                <input
                  type="text"
                  className="form-input"
                  value={data.title || data.inquiry_title}
                  readOnly
                  disabled
                />
              </div>
              <div className="form-group">
                <label className="form-label">문의 내용</label>
                <textarea
                  className="form-textarea"
                  value={data.content || data.inquiry_content}
                  readOnly
                  disabled
                  style={{ minHeight: 120 }}
                />
              </div>
              <div className="form-group">
                <label className="form-label">답변 내용</label>
                <textarea
                  className="form-textarea"
                  id="answer"
                  placeholder="답변 내용을 입력하세요."
                  name="answer"
                  onChange={e => setAnswer(e.target.value)}
                  value={answer}
                  style={{ minHeight: 200 }}
                />
              </div>
              <div className="form-actions">
                <button id='btnSave' type="submit" className="action-btn primary-btn">
                  <span className="btn-icon">💾</span>
                  답변 등록
                </button>
                <button id='btnCancel' type="button" className="action-btn cancel-btn" onClick={list_all}>
                  <span className="btn-icon">❌</span>
                  취소
                </button>
              </div>
            </form>
          </div>
        </>
      )}

      {/* 내장 스타일 (Inquiry_update.js와 동일) */}
      <style>
        {`
        .notice-update-container {
          max-width: 900px;
          margin: 0 auto;
          padding: 0 20px;
          font-family: 'Segoe UI', 'Roboto', sans-serif;
        }
        .access-denied {
          display: flex;
          justify-content: center;
          align-items: center;
          min-height: 60vh;
        }
        .access-denied-content {
          text-align: center;
          background: white;
          padding: 48px 40px;
          border-radius: 16px;
          border: 1px solid #e8f2ff;
          box-shadow: 0 4px 16px rgba(0,0,0,0.08);
          max-width: 400px;
        }
        .access-denied-icon {
          font-size: 48px;
          margin-bottom: 20px;
        }
        .access-denied-content h3 {
          color: #324a73;
          font-size: 20px;
          font-weight: 700;
          margin: 0 0 12px 0;
        }
        .access-denied-content p {
          color: #6b7280;
          font-size: 14px;
          margin: 0 0 24px 0;
          line-height: 1.5;
        }
        .login-btn {
          background: linear-gradient(90deg, #5f90fa 60%, #67e8f9 100%);
          color: white;
          text-decoration: none;
          padding: 12px 24px;
          border-radius: 12px;
          font-weight: 600;
          display: inline-block;
          transition: all 0.2s ease;
          box-shadow: 0 2px 8px rgba(95,144,250,0.3);
        }
        .login-btn:hover {
          background: linear-gradient(90deg, #2563eb 70%, #06b6d4 100%);
          transform: translateY(-1px);
          box-shadow: 0 4px 12px rgba(95,144,250,0.4);
          color: white;
        }
        .update-header {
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
        .update-title {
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
        .form-container {
          background: white;
          border-radius: 16px;
          border: 1px solid #e8f2ff;
          box-shadow: 0 2px 8px rgba(0,0,0,0.07);
          overflow: hidden;
        }
        .update-form {
          padding: 32px;
        }
        .form-group {
          margin-bottom: 24px;
        }
        .form-label {
          display: block;
          color: #374151;
          font-size: 14px;
          font-weight: 600;
          margin-bottom: 8px;
          text-align: left; 
        }
        .form-input {
          width: 100%;
          padding: 12px 16px;
          border: 2px solid #e5e7eb;
          border-radius: 12px;
          font-size: 14px;
          font-family: inherit;
          transition: all 0.2s ease;
          background: #fafbfc;
        }
        .form-input:focus {
          outline: none;
          border-color: #5f90fa;
          background: white;
          box-shadow: 0 0 0 3px rgba(95,144,250,0.1);
        }
        .form-textarea {
          width: 100%;
          min-height: 200px;
          padding: 16px;
          border: 2px solid #e5e7eb;
          border-radius: 12px;
          font-size: 14px;
          font-family: inherit;
          resize: vertical;
          transition: all 0.2s ease;
          background: #fafbfc;
          line-height: 1.6;
        }
        .form-textarea:focus {
          outline: none;
          border-color: #5f90fa;
          background: white;
          box-shadow: 0 0 0 3px rgba(95,144,250,0.1);
        }
        .form-actions {
          display: flex;
          gap: 12px;
          justify-content: center;
          margin-top: 32px;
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
        .cancel-btn {
          background: #fef2f2;
          color: #dc2626;
          border: 2px solid #fecaca;
        }
        .cancel-btn:hover {
          background: #fecaca;
          color: #b91c1c;
          transform: translateY(-1px);
        }
        @media (max-width: 768px) {
          .notice-update-container { padding: 0 16px; }
          .update-header { padding: 20px; }
          .header-content { flex-direction: column; align-items: flex-start; }
          .update-title { font-size: 20px; }
          .update-form { padding: 24px 20px; }
          .form-actions { flex-direction: column; }
          .action-btn { justify-content: center; width: 100%; }
          .access-denied-content { padding: 32px 24px; margin: 0 16px; }
        }
        @media (max-width: 480px) {
          .breadcrumb { font-size: 12px; }
          .form-input, .form-textarea { font-size: 16px; }
          .btn-icon { font-size: 14px; }
        }
        `}
      </style>
    </div>
  )
}

export default Inquiry_answer;
