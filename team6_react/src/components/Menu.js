import React, { useContext } from 'react';
import { Link } from 'react-router-dom';
import { GlobalContext } from './GlobalContext';
import {getIP} from '../components/Tool';

function Menu() {
  const { sw, isAdmin, nickname } = useContext(GlobalContext);

  return (
    <nav style={{
      width: '100%',
      background: 'linear-gradient(90deg,#fafbfc 60%, #e4f0ff 100%)',
      boxShadow: '0 2px 8px rgba(0,0,0,0.07)',
      borderRadius: '16px',
      padding: '12px 28px',
      margin: '24px auto 24px auto',
      display: 'flex',
      alignItems: 'center',
      justifyContent: 'space-between',
      maxWidth: '900px',
      fontFamily: "'Segoe UI', 'Roboto', sans-serif",
    }}>
      {/* 왼쪽: 기본 메뉴 */}
      <div style={{ display: 'flex', gap: '18px', alignItems: 'center', flexWrap: 'wrap' }}>
        <a className="menu-link" href="http://121.78.128.122:9093/">Home</a>
        {/* <Link className="menu-link" to="/">Home</Link> */}
        <Link className="menu-link" to="/notice/notice_all">공지사항</Link>
        <Link className="menu-link" to="/findGym">근처 헬스장 찾기</Link>
        <Link className="menu-link" to="/backoffice/test">관리 탭</Link>
        {!isAdmin && (
          <Link className="menu-link" to="/inquiry/my">문의사항</Link>
        )}
        {isAdmin && (
          <Link className="menu-link" to="/inquiry/list_all">문의사항 관리</Link>
        )}
      </div>

      {/* 오른쪽: 사용자 관련 메뉴 */}
      <div style={{ display: 'flex', gap: '14px', alignItems: 'center' }}>
        {sw ? (
          isAdmin ? (
            <>
              <span className="badge admin">{nickname || '관리자'} (관리자)</span>
              <Link className="menu-btn" to="/employee/logout">로그아웃</Link>
              
            </>
          ) : (
            <>
              <span className="badge user">{nickname || '회원'}님</span>
              <Link className="menu-btn" to="/member/logout">로그아웃</Link>
              
            </>
          )
        ) : (
          <>
            <Link className="menu-btn" to="/login">로그인</Link>
          </>
        )}
      </div>

      {/* 내장 스타일 */}
      <style>
        {`
        .menu-link {
          color: #324a73;
          text-decoration: none;
          font-weight: 500;
          padding: 7px 14px;
          border-radius: 8px;
          transition: background 0.15s, color 0.15s;
        }
        .menu-link:hover {
          background: #e4f0ff;
          color: #2258c5;
        }
        .menu-btn {
          color: #fff;
          background: linear-gradient(90deg,#5f90fa 60%, #67e8f9 100%);
          border-radius: 8px;
          padding: 7px 16px;
          font-weight: 600;
          text-decoration: none;
          transition: background 0.15s, box-shadow 0.15s;
          box-shadow: 0 1px 4px rgba(90,140,240,0.08);
        }
        .menu-btn:hover {
          background: linear-gradient(90deg,#2563eb 70%, #06b6d4 100%);
          color: #fff;
        }
        .badge {
          padding: 6px 13px;
          border-radius: 12px;
          font-weight: bold;
          font-size: 15px;
          margin-right: 6px;
        }
        .badge.user {
          background: #e4f0ff;
          color: #2770c7;
        }
        .badge.admin {
          background: #e5f6db;
          color: #24a148;
        }
        @media (max-width: 700px) {
          nav {
            flex-direction: column !important;
            padding: 12px 5vw;
            gap: 16px !important;
          }
          nav > div {
            flex-direction: column;
            gap: 7px !important;
          }
        }
        `}
      </style>
    </nav>
  );
}

export default Menu;