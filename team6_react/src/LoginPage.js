import React, { useState } from 'react';
import EmployeeLogin from './staff/EmployeeLogin_LocalStorage';
import MemberLogin from './member/MemberLogin_LocalStorage';

function LoginPage() {
  const [loginType, setLoginType] = useState('member');

  return (
    <div style={{
      minHeight: '100vh',
      background: 'linear-gradient(120deg, #e0eaff 0%, #fafcff 80%, #e4f9f7 100%)',
      display: 'flex',
      alignItems: 'center',
      justifyContent: 'center',
      fontFamily: "'Segoe UI', 'Roboto', sans-serif",
      padding: '20px'
    }}>
      <div style={{
        maxWidth: '1000px',
        width: '100%',
        borderRadius: '24px',
        boxShadow: '0 8px 32px rgba(0,70,200,0.15)',
        background: '#fff',
        padding: '48px 40px',
        margin: '20px',
        position: 'relative',
        animation: 'fadeIn 0.8s cubic-bezier(0.35, 1.13, 0.56, 1.11)'
      }}>
        
        {/* 헤더 */}
        <div style={{ textAlign: 'center', marginBottom: '40px' }}>
          <div style={{
            width: '72px',
            height: '72px',
            background: 'linear-gradient(90deg, #5f90fa 60%, #67e8f9 100%)',
            borderRadius: '20px',
            margin: '0 auto 24px',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            boxShadow: '0 4px 16px rgba(95, 144, 250, 0.3)'
          }}>
            <div style={{
              width: '32px',
              height: '32px',
              background: 'white',
              borderRadius: '8px',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center'
            }}>
              <div style={{
                width: '16px',
                height: '16px',
                background: '#2855a6',
                borderRadius: '50%'
              }}></div>
            </div>
          </div>
          
          <h2 style={{
            fontSize: '2.2rem',
            fontWeight: 700,
            color: '#2855a6',
            letterSpacing: '-1.5px',
            margin: '0 0 8px 0'
          }}>로그인</h2>
          
          <div style={{ 
            color: '#aaa', 
            fontSize: 15, 
            marginTop: 6 
          }}>회원 또는 관리자로 로그인</div>
        </div>

        {/* 로그인 타입 토글 버튼 */}
        <div style={{
          display: 'flex',
          justifyContent: 'center',
          gap: 12,
          marginBottom: 35,
        }}>
          <button
            style={{
              minWidth: 130,
              padding: '12px 20px',
              borderRadius: 16,
              fontWeight: 600,
              fontSize: 16,
              border: loginType === 'member' ? '2px solid #3a7bf6' : '2px solid #e0e7ef',
              background: loginType === 'member'
                ? 'linear-gradient(90deg, #5f90fa 60%, #67e8f9 100%)'
                : '#f5f8fa',
              color: loginType === 'member' ? '#fff' : '#324a73',
              boxShadow: loginType === 'member'
                ? '0 4px 16px rgba(95, 144, 250, 0.25)'
                : '0 2px 8px rgba(90,140,240,0.06)',
              transform: loginType === 'member' ? 'translateY(-2px)' : 'none',
              cursor: 'pointer',
              transition: 'all 0.2s cubic-bezier(0.4, 0, 0.2, 1)',
            }}
            onClick={() => setLoginType('member')}
            type="button"
            onMouseEnter={(e) => {
              if (loginType !== 'member') {
                e.target.style.background = '#e4f0ff';
                e.target.style.color = '#2258c5';
                e.target.style.transform = 'translateY(-1px)';
              }
            }}
            onMouseLeave={(e) => {
              if (loginType !== 'member') {
                e.target.style.background = '#f5f8fa';
                e.target.style.color = '#324a73';
                e.target.style.transform = 'none';
              }
            }}
          >
            회원 로그인
          </button>
          
          <button
            style={{
              minWidth: 130,
              padding: '12px 20px',
              borderRadius: 16,
              fontWeight: 600,
              fontSize: 16,
              border: loginType === 'admin' ? '2px solid #24a148' : '2px solid #e0e7ef',
              background: loginType === 'admin'
                ? 'linear-gradient(90deg, #24a148 60%, #4ade80 100%)'
                : '#f5f8fa',
              color: loginType === 'admin' ? '#fff' : '#324a73',
              boxShadow: loginType === 'admin'
                ? '0 4px 16px rgba(36, 161, 72, 0.25)'
                : '0 2px 8px rgba(90,140,240,0.06)',
              transform: loginType === 'admin' ? 'translateY(-2px)' : 'none',
              cursor: 'pointer',
              transition: 'all 0.2s cubic-bezier(0.4, 0, 0.2, 1)',
            }}
            onClick={() => setLoginType('admin')}
            type="button"
            onMouseEnter={(e) => {
              if (loginType !== 'admin') {
                e.target.style.background = '#e5f6db';
                e.target.style.color = '#24a148';
                e.target.style.transform = 'translateY(-1px)';
              }
            }}
            onMouseLeave={(e) => {
              if (loginType !== 'admin') {
                e.target.style.background = '#f5f8fa';
                e.target.style.color = '#324a73';
                e.target.style.transform = 'none';
              }
            }}
          >
            관리자 로그인
          </button>
        </div>

        {/* 선택된 로그인 타입 배지 */}
        <div style={{ textAlign: 'center', marginBottom: 24 }}>
          <span style={{
            display: 'inline-block',
            padding: '8px 20px',
            borderRadius: 16,
            fontWeight: 600,
            fontSize: 15,
            background: loginType === 'member' ? '#e4f0ff' : '#e5f6db',
            color: loginType === 'member' ? '#2770c7' : '#24a148',
            letterSpacing: '-0.5px',
            boxShadow: '0 2px 8px rgba(0,0,0,0.05)',
            animation: 'badgeSlide 0.3s ease-out'
          }}>
            {loginType === 'member' ? '회원 로그인' : '관리자 로그인'}
          </span>
        </div>

        {/* 로그인 폼 컨테이너 */}
        <div style={{
          background: 'linear-gradient(90deg, #fafbfc 60%, #e4f0ff 100%)',
          borderRadius: '20px',
          padding: '32px',
          border: '1px solid #e0e7ef',
          boxShadow: '0 4px 16px rgba(0,70,200,0.08)',
          animation: 'formSlide 0.5s ease-out 0.2s both'
        }}>
          {loginType === 'member' ? <MemberLogin /> : <EmployeeLogin />}
        </div>

        {/* 애니메이션용 스타일 */}
        <style>{`
          @keyframes fadeIn { 
            from { 
              opacity: 0; 
              transform: translateY(30px); 
            } 
            to { 
              opacity: 1; 
              transform: translateY(0); 
            }
          }
          
          @keyframes badgeSlide {
            from {
              opacity: 0;
              transform: scale(0.8);
            }
            to {
              opacity: 1;
              transform: scale(1);
            }
          }
          
          @keyframes formSlide {
            from {
              opacity: 0;
              transform: translateY(20px);
            }
            to {
              opacity: 1;
              transform: translateY(0);
            }
          }
          
          /* 반응형 디자인 */
          @media (max-width: 520px) {
            .login-container {
              margin: 16px !important;
              padding: 32px 24px !important;
            }
            .toggle-buttons {
              flex-direction: column !important;
              gap: 8px !important;
            }
            .toggle-buttons button {
              min-width: auto !important;
              width: 100% !important;
            }
          }
        `}</style>
      </div>
    </div>
  );
}

export default LoginPage;