// src/employee/EmployeeLogout.js
import React, { useContext } from 'react';
import '../App.css';
import { GlobalContext } from '../components/GlobalContext';
import { getIP } from '../components/Tool';

function EmployeeLogout() {
  const { setSw, setStaff_uuid } = useContext(GlobalContext);

  fetch(`http://${getIP()}:9093/api/member/staff_logout`, {
    method: 'POST',
  })
    .then((res) => res.json())
    .then((result) => {
      if (result.logout === true) {
        setSw(false);
        setStaff_uuid(0);
        // 로그아웃 시 sessionStorage에서 제거
        sessionStorage.removeItem('sw');
        sessionStorage.removeItem('staff_uuid');
      } else {
        alert('로그아웃에 실패했습니다.\n다시 시도해주세요.');
      }
    })
    .catch((err) => console.error(err));

  return (
    <>
      <h5>이용해 주셔서 감사합니다. 즐거운 하루 되세요~</h5>
    </>
  );
}

export default EmployeeLogout;