import '../App.css';

import React, { useState, useContext, useEffect } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { GlobalContext } from '../components/GlobalContext';
import { getIP, formatDateTime } from '../components/Tool';

// 엔터키로 포커스 이동
function enter_chk(event, nextTag){
  if(event.keyCode === 13){
    document.getElementById(nextTag).focus();
  }
}

function Inquiry_update() {
  const [title, setTitle] = useState('');
  const [content, setContent] = useState('');
  const [category, setCategory] = useState('');
  const { sw } = useContext(GlobalContext); // 전역 변수(로그인 여부 등)
  const { inquiry_id } = useParams(); // inquiry_id param 추출
  const [data, setData] = useState(null);
  const navigate = useNavigate();

  // 기존 데이터 불러오기
  useEffect(() => {
    fetch(`http://${getIP()}:9093/api/inquiry/read/${inquiry_id}`, {
      method: 'GET'
    })
      .then(result => result.json())
      .then(result => {
        setData(result);
        setTitle(result.title || result.inquiry_title);
        setContent(result.content || result.inquiry_content);
        setCategory(result.category || '');
      })
      .catch(err => {
        alert('문의사항 정보를 불러오는 데 실패했습니다.');
        navigate('/inquiry/my');
      });
  }, [inquiry_id, navigate]);

  if (!data) return null; // 데이터가 없으면 렌더X

  // 수정 처리
  const send = (event) => {
    fetch(`http://${getIP()}:9093/api/inquiry/update/${inquiry_id}`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        title,
        content,
        category,
        rdate: formatDateTime(new Date())
      })
    })
      .then(result => result.json())
      .then(result => {
        if (result && result.inquiry_id > 0) {
          alert('문의사항이 수정되었습니다.');
          navigate('/inquiry/my');
        } else {
          alert('수정에 실패했습니다. 다시 시도해주세요.');
        }
      })
      .catch(err => {
        alert('수정 중 오류가 발생했습니다.');
      });

    event.preventDefault();
  };

  const list_all = () => {
    navigate('/inquiry/my');
  };

  return (
    <div className="notice-update-container">
      {sw === false ? (
        <div className="access-denied">
          <div className="access-denied-content">
            <div className="access-denied-icon">🔒</div>
            <h3>로그인 후 이용 가능합니다</h3>
            <p>문의사항 수정은 로그인한 사용자만 가능합니다.</p>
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
                <span className="title-icon">✏️</span>
                문의사항 수정
              </h2>
              <div className="breadcrumb">
                <Link to="/inquiry/my" className="breadcrumb-link">내 문의</Link>
                <span className="breadcrumb-separator"></span>
                <span className="breadcrumb-current">수정</span>
              </div>
            </div>
          </div>
          {/* 폼 */}
          <div className="form-container">
            <form onSubmit={send} className="update-form">
              <div className="form-group">
                <label className="form-label">제목</label>
                <input
                  type="text"
                  className="form-input"
                  id="title"
                  placeholder="문의 제목"
                  name="title"
                  autoFocus='autoFocus'
                  onKeyDown={e => enter_chk(e, 'content')}
                  onChange={e => setTitle(e.target.value)}
                  value={title}
                />
              </div>
              <div className="form-group">
                <label className="form-label">카테고리</label>
                <input
                  type="text"
                  className="form-input"
                  id="category"
                  placeholder="카테고리"
                  name="category"
                  onChange={e => setCategory(e.target.value)}
                  value={category}
                />
              </div>
              <div className="form-group">
                <label className="form-label">내용</label>
                <textarea
                  className="form-textarea"
                  id="content"
                  placeholder="문의 내용"
                  name="content"
                  onChange={e => setContent(e.target.value)}
                  value={content}
                />
              </div>
              <div className="form-actions">
                <button id='btnSave' type="submit" className="action-btn primary-btn">
                  <span className="btn-icon">💾</span>
                  저장하기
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

      {/* 내장 스타일 */}
      <style>
        {`
        .notice-update-container {
          max-width: 900px;
          margin: 0 auto;
          padding: 0 20px;
          font-family: 'Segoe UI', 'Roboto', sans-serif;
        }

        /* 접근 거부 스타일 */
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

        /* 헤더 스타일 */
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

        /* 폼 스타일 */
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

        /* 액션 버튼 스타일 */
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

        /* 반응형 디자인 */
        @media (max-width: 768px) {
          .notice-update-container {
            padding: 0 16px;
          }

          .update-header {
            padding: 20px;
          }

          .header-content {
            flex-direction: column;
            align-items: flex-start;
          }

          .update-title {
            font-size: 20px;
          }

          .update-form {
            padding: 24px 20px;
          }

          .form-actions {
            flex-direction: column;
          }

          .action-btn {
            justify-content: center;
            width: 100%;
          }

          .access-denied-content {
            padding: 32px 24px;
            margin: 0 16px;
          }
        }

        @media (max-width: 480px) {
          .breadcrumb {
            font-size: 12px;
          }

          .form-input,
          .form-textarea {
            font-size: 16px; /* iOS 줌 방지 */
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

export default Inquiry_update;