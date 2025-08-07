import '../App.css';

import React, { useState, useContext, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { GlobalContext } from '../components/GlobalContext';

import {getIP} from '../components/Tool';

import UpdateImg from './images/update.png'; // 수정, /src/notice/images/update.png
import DeleteImg from './images/delete.png'; // 삭제, /src/notice/images/delete.png

// 함수의 첫자는 대문자를 사용, 미사용시 에러 발생
function Notice_all() {
  const { sw } = useContext(GlobalContext); // 프로젝트 전체 전역 변수
  const [data, setData] = useState(null);   // 현재 파일 전역 변수
  console.log("-> sessionStorage.getItem('sw'): " + sessionStorage.getItem('sw')); // null
  console.log("-> sessionStorage.getItem('staff_uuid'): " + sessionStorage.getItem('staff_uuid')); // null

  useEffect(() => {
    // http://localhost:9093/notice/list_all
    fetch('http://'+getIP()+':9093/api/notice/list_all', { // Spring Boot JPA
      method: 'GET'
    })
    .then(result => result.json()) // 응답
    .then(result => {
      setData(result);
    })
    .catch(err => console.error(err))
  }, []); // []: 최초 1회만 렌더링 실행

  return (
    <div className="notice-container">
      {/* 헤더 섹션 */}
      <div className="notice-header">
        <div className="header-content">
          <h2 className="notice-title">
            <span className="title-icon">📢</span>
            Fit4U 공지사항
          </h2>
          {sw === true && (
            <Link to="/notice/create" className="create-btn">
              <span className="btn-icon">✏️</span>
              새 공지 작성
            </Link>
          )}
        </div>
      </div>

      {/* 공지사항 리스트 */}
      <div className="notice-list">
        {data && data.length > 0 ? (
          data.map((item, index) => (
            <div key={index} className="notice-item">
              <div className="notice-content">
                <Link to={`/notice/read/${item.notice_uuid}`} className="notice-link">
                  <div className="notice-main">
                    <h3 className="notice-item-title">{item.notice_title}</h3>
                    <div className="notice-meta">
                      <span className="notice-date">{item.rdate}</span>
                    </div>
                  </div>
                </Link>
                
                {sw === true && (
                  <div className="notice-actions">
                    <Link to={`/notice/update/${item.notice_uuid}`} className="action-btn update-btn">
                      <img src={UpdateImg} alt="수정" />
                      <span>수정</span>
                    </Link>
                    <Link to={`/notice/delete/${item.notice_uuid}`} className="action-btn delete-btn">
                      <img src={DeleteImg} alt="삭제" />
                      <span>삭제</span>
                    </Link>
                  </div>
                )}
              </div>
            </div>
          ))
        ) : (
          <div className="no-notices">
            <div className="no-notices-icon">📋</div>
            <p>등록된 공지사항이 없습니다.</p>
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
  ) 
}

export default Notice_all;