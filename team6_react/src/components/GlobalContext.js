// src/components/GlobalContext.js
import React, { createContext, useState, useEffect } from 'react';

// 전역 Context 생성
const GlobalContext = createContext();

const GlobalProvider = ({ children }) => {
  // 초기값을 sessionStorage에서 가져오도록 함
  const [sw, setSw] = useState(() => sessionStorage.getItem('sw') === 'true');
  console.log("-> sessionStorage.getItem('sw'): " + sessionStorage.getItem('sw')); // null

  const [isAdmin, setIsAdmin] = useState(() => sessionStorage.getItem('isAdmin') === 'true');
  const [nickname, setNickname] = useState(() => sessionStorage.getItem('nickname') || '');


  const [staff_uuid, setStaff_uuid] = useState(
    () => Number(sessionStorage.getItem('staff_uuid') || 0)
  );

  console.log("-> sessionStorage.getItem('staff_uuid'): " + sessionStorage.getItem('staff_uuid')); // null
  console.log("-> sessionStorage.getItem('staff_uuid') || 0: " + sessionStorage.getItem('staff_uuid') || 0); // null
  console.log("-> Number(sessionStorage.getItem('staff_uuid') || 0): " + Number(sessionStorage.getItem('staff_uuid') || 0)); // 0


  // (기존) paging용 전역변수
  sessionStorage.setItem('nextIndex', 0);

  // sw 상태가 바뀔 때마다 sessionStorage에 저장
  useEffect(() => {
    sessionStorage.setItem('sw', sw ? 'true' : 'false');
  }, [sw]);

  // staff_uuid가 바뀔 때마다 sessionStorage에 저장/삭제
  useEffect(() => {
    if (staff_uuid) {
      sessionStorage.setItem('staff_uuid', staff_uuid);
    } else {
      sessionStorage.removeItem('staff_uuid');
    }}, [staff_uuid]);

  useEffect(() => {
    sessionStorage.setItem('isAdmin', isAdmin ? 'true' : 'false');
  }, [isAdmin]);

  useEffect(() => {
    sessionStorage.setItem('nickname', nickname);
  }, [nickname]);


  return (
    <GlobalContext.Provider value={{ 
      sw, setSw, 
      staff_uuid, setStaff_uuid, 
      isAdmin, setIsAdmin,
      nickname, setNickname,
      }}>
      {children}
    </GlobalContext.Provider>
  );
};

export { GlobalContext, GlobalProvider };