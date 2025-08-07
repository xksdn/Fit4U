import React, { useState, useContext, useEffect } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { GlobalContext } from '../components/GlobalContext';
import { getIP } from '../components/Tool';

function Inquiry_delete() {
  const { sw } = useContext(GlobalContext);
  const { inquiry_id } = useParams();
  const [data, setData] = useState(null);
  const [showDeleteModal, setShowDeleteModal] = useState(false);
  const [isDeleting, setIsDeleting] = useState(false);
  const navigate = useNavigate();

  // 문의사항 상세 데이터 조회
  useEffect(() => {
    fetch(`http://${getIP()}:9093/api/inquiry/read/${inquiry_id}`)
      .then(res => {
        if (!res.ok) throw new Error('불러오기 실패');
        return res.json();
      })
      .then(result => setData(result))
      .catch(err => {
        alert('문의사항을 불러오는 데 실패했습니다.');
        navigate('/inquiry/my');
      });
  }, [inquiry_id, navigate]);

  const list_all = () => navigate('/inquiry/my');
  const edit_inquiry = () => navigate(`/inquiry/update/${inquiry_id}`);

  // 삭제 버튼 클릭 시 모달 오픈
  const handleDeleteClick = () => setShowDeleteModal(true);

  // 삭제 확인
  const handleDeleteConfirm = async () => {
    setIsDeleting(true);
    try {
      const response = await fetch(`http://${getIP()}:9093/api/inquiry/delete/${inquiry_id}`, {
        method: 'POST'
      });
      if (response.ok) {
        setShowDeleteModal(false);
        alert('문의사항이 삭제되었습니다.');
        navigate('/inquiry/my');
      } else {
        alert('삭제에 실패했습니다. 다시 시도해주세요.');
        setIsDeleting(false);
      }
    } catch (error) {
      alert('삭제 중 오류가 발생했습니다.');
      setIsDeleting(false);
    }
  };

  const handleDeleteCancel = () => setShowDeleteModal(false);

  if (!data) {
    return (
      <div className="inquiry-read-container">
        <div className="loading-container">
          <div className="loading-spinner"></div>
          <p>문의사항을 불러오는 중...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="inquiry-read-container">
      {/* 헤더 */}
      <div className="read-header">
        <div className="header-content">
          <h2 className="read-title">
            <span className="title-icon">❓</span>
            문의사항
          </h2>
          <div className="breadcrumb">
            <a href="/inquiry/my" className="breadcrumb-link">문의사항</a>
            <span className="breadcrumb-separator">›</span>
            <span className="breadcrumb-current">상세보기</span>
          </div>
        </div>
      </div>

      {/* 문의사항 내용 */}
      <div className="inquiry-content-container">
        <div className="inquiry-header-info">
          <h1 className="inquiry-title">{data.title || data.inquiry_title}</h1>
          <div className="inquiry-meta">
            <span className="inquiry-date">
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

        <div className="inquiry-content">
          <div className="content-text">
            {(data.content || data.inquiry_content).split('\n').map((line, index) => (
              <React.Fragment key={index}>
                {line}<br />
              </React.Fragment>
            ))}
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
          {sw && (
            <>
              <button
                type="button"
                className="action-btn primary-btn"
                onClick={edit_inquiry}
              >
                <span className="btn-icon">✏️</span>
                수정하기
              </button>
              <button
                type="button"
                className="action-btn danger-btn"
                onClick={handleDeleteClick}
              >
                <span className="btn-icon">🗑️</span>
                삭제하기
              </button>
            </>
          )}
        </div>
      </div>

      {/* 삭제 확인 모달 */}
      {showDeleteModal && (
        <div className="modal-overlay" onClick={handleDeleteCancel}>
          <div className="modal-container" onClick={e => e.stopPropagation()}>
            <div className="modal-header">
              <div className="modal-icon">
                <span className="warning-icon">⚠️</span>
              </div>
              <h3 className="modal-title">문의사항 삭제</h3>
            </div>
            <div className="modal-content">
              <p className="modal-message">
                정말로 이 문의사항을 삭제하시겠습니까?
              </p>
              <p className="modal-sub-message">
                삭제된 문의사항은 복구할 수 없습니다.
              </p>
            </div>
            <div className="modal-actions">
              <button
                type="button"
                className="modal-btn cancel-btn"
                onClick={handleDeleteCancel}
                disabled={isDeleting}
              >
                취소
              </button>
              <button
                type="button"
                className="modal-btn confirm-btn"
                onClick={handleDeleteConfirm}
                disabled={isDeleting}
              >
                {isDeleting ? (
                  <>
                    <div className="btn-spinner"></div>
                    삭제 중...
                  </>
                ) : (
                  '삭제하기'
                )}
              </button>
            </div>
          </div>
        </div>
      )}

      {/* 내장 스타일 */}
      <style>
        {`
        .inquiry-read-container {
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

        /* 문의사항 내용 컨테이너 */
        .inquiry-content-container {
          background: white;
          border-radius: 16px;
          border: 1px solid #e8f2ff;
          box-shadow: 0 2px 8px rgba(0,0,0,0.07);
          overflow: hidden;
        }

        /* 문의사항 헤더 정보 */
        .inquiry-header-info {
          padding: 32px 32px 24px 32px;
          border-bottom: 2px solid #f1f5f9;
          background: linear-gradient(90deg, #fefefe 60%, #f8fafc 100%);
        }

        .inquiry-title {
          color: #1e293b;
          font-size: 26px;
          font-weight: 700;
          margin: 0 0 16px 0;
          line-height: 1.3;
        }

        .inquiry-meta {
          display: flex;
          align-items: center;
          gap: 16px;
        }

        .inquiry-date {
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

        /* 문의사항 내용 */
        .inquiry-content {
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

        .danger-btn {
          background: linear-gradient(90deg, #ef4444 60%, #f87171 100%);
          color: white;
          box-shadow: 0 2px 8px rgba(239,68,68,0.3);
        }

        .danger-btn:hover {
          background: linear-gradient(90deg, #dc2626 70%, #ef4444 100%);
          transform: translateY(-1px);
          box-shadow: 0 4px 12px rgba(239,68,68,0.4);
        }

        /* 모달 스타일 */
        .modal-overlay {
          position: fixed;
          top: 0;
          left: 0;
          right: 0;
          bottom: 0;
          background: rgba(0, 0, 0, 0.5);
          display: flex;
          justify-content: center;
          align-items: center;
          z-index: 1000;
          backdrop-filter: blur(4px);
        }

        .modal-container {
          background: white;
          border-radius: 20px;
          max-width: 480px;
          width: 90%;
          max-height: 80vh;
          overflow: hidden;
          animation: modalSlideIn 0.3s ease-out;
          box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
        }

        @keyframes modalSlideIn {
          from {
            opacity: 0;
            transform: translateY(-20px) scale(0.95);
          }
          to {
            opacity: 1;
            transform: translateY(0) scale(1);
          }
        }

        .modal-header {
          justify-content: center !important;
          padding: 32px 32px 16px 32px;
          text-align: center !important;
          border-bottom: 1px solid #f1f5f9;
        }

        .modal-icon {
          margin-bottom: 16px;
        }

        .warning-icon {
          font-size: 48px;
          display: inline-block;
        }

        .modal-title {
          color: #1e293b;
          font-size: 22px;
          font-weight: 700;
          margin: 0;
          text-align: center !important;
        }

        .modal-content {
          padding: 24px 32px;
          text-align: center;
        }

        .modal-message {
          color: #374151;
          font-size: 16px;
          font-weight: 600;
          margin: 0 0 8px 0;
          line-height: 1.5;
        }

        .modal-sub-message {
          color: #6b7280;
          font-size: 14px;
          margin: 0;
          line-height: 1.4;
        }

        .modal-actions {
          padding: 16px 32px 32px 32px;
          display: flex;
          gap: 12px;
          justify-content: center;
        }

        .modal-btn {
          display: flex;
          align-items: center;
          justify-content: center;
          gap: 6px;
          padding: 12px 24px;
          border: none;
          border-radius: 12px;
          font-size: 14px;
          font-weight: 600;
          cursor: pointer;
          transition: all 0.2s ease;
          font-family: inherit;
          min-width: 100px;
        }

        .modal-btn:disabled {
          opacity: 0.7;
          cursor: not-allowed;
        }

        .cancel-btn {
          background: #f3f4f6;
          color: #374151;
          border: 2px solid #e5e7eb;
        }

        .cancel-btn:hover:not(:disabled) {
          background: #e5e7eb;
          color: #1f2937;
        }

        .confirm-btn {
          background: linear-gradient(90deg, #ef4444 60%, #f87171 100%);
          color: white;
          box-shadow: 0 2px 8px rgba(239,68,68,0.3);
        }

        .confirm-btn:hover:not(:disabled) {
          background: linear-gradient(90deg, #dc2626 70%, #ef4444 100%);
          transform: translateY(-1px);
          box-shadow: 0 4px 12px rgba(239,68,68,0.4);
        }

        .btn-spinner {
          width: 16px;
          height: 16px;
          border: 2px solid rgba(255, 255, 255, 0.3);
          border-top: 2px solid white;
          border-radius: 50%;
          animation: spin 1s linear infinite;
        }

        /* 반응형 디자인 */
        @media (max-width: 768px) {
          .inquiry-read-container {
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

          .inquiry-header-info {
            padding: 24px 20px 20px 20px;
          }

          .inquiry-title {
            font-size: 22px;
          }

          .inquiry-content {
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

          .modal-container {
            width: 95%;
          }

          .modal-header {
            padding: 24px 20px 16px 20px;
          }

          .modal-content {
            padding: 20px;
          }

          .modal-actions {
            padding: 16px 20px 24px 20px;
            flex-direction: column;
          }

          .modal-btn {
            width: 100%;
          }
        }

        @media (max-width: 480px) {
          .breadcrumb {
            font-size: 12px;
          }

          .inquiry-title {
            font-size: 20px;
          }

          .content-text {
            font-size: 14px;
            line-height: 1.7;
          }

          .btn-icon {
            font-size: 14px;
          }

          .modal-title {
            font-size: 20px;
          }

          .modal-message {
            font-size: 15px;
          }
        }
        `}
      </style>
    </div>
  )
}

export default Inquiry_delete;