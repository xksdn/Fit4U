// -----------------------------------------------------------------------
// LocalStorage에 로그인 정보 저장
// -----------------------------------------------------------------------

import '../App.css';

import React, { useState, useEffect, useContext } from 'react';
import { Link } from 'react-router-dom';
import { GlobalContext } from '../components/GlobalContext';
import { getIP } from '../components/Tool';

function enter_chk(event, nextTag){
  if(event.keyCode === 13){
    document.getElementById(nextTag).focus();
  }
}

function MemberLogin() {
  const [id, setId] = useState('');
  const [passwd, setPasswd] = useState('');
  const [saveId, setSaveId] = useState(false);
  const [savePasswd, setSavePasswd] = useState(false);
  const { sw, isAdmin, nickname, setSw, setIsAdmin, setNickname } = useContext(GlobalContext);

  // localStorage에서 데이터 불러오기
  useEffect(() => {
    const storedId = localStorage.getItem('savedId');
    const storedPw = localStorage.getItem('savedPasswd');
    if (storedId) {
      setId(storedId);
      setSaveId(true);
    }
    if (storedPw) {
      setPasswd(storedPw);
      setSavePasswd(true);
    }
  }, []);

  const idChange = e => {
    const v = e.target.value;
    setId(v);
    if (saveId) localStorage.setItem('savedId', v);
  };
  const passwdChange = e => {
    const v = e.target.value;
    setPasswd(v);
    if (savePasswd) localStorage.setItem('savedPasswd', v);
  };

  const onSaveIdToggle = e => {
    setSaveId(e.target.checked);
    if (e.target.checked) localStorage.setItem('savedId', id);
    else localStorage.removeItem('savedId');
  };
  const onSavePwToggle = e => {
    setSavePasswd(e.target.checked);
    if (e.target.checked) localStorage.setItem('savedPasswd', passwd);
    else localStorage.removeItem('savedPasswd');
  };

  const send = event => {
    event.preventDefault();
    fetch(`http://${getIP()}:9093/api/member/member_login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ member_id: id, member_pwd: passwd })
    })
    .then(res => res.json())
    .then(result => {
      console.log("-> result: ", result);
      if (result.sw) {
        setSw(true);
        setIsAdmin(false);
        setNickname(result.nickname);
        sessionStorage.setItem('member_uuid', result.member_uuid);  
      } else {
        alert('아이디 또는 패스워드가 일치하지 않습니다.');
      }
    })
    .catch(err => console.error(err));
  };

  const test = () => {
    const tId = 'admin', tPw = '1234';
    setId(tId);
    setPasswd(tPw);
    if (saveId) localStorage.setItem('savedId', tId);
    if (savePasswd) localStorage.setItem('savedPasswd', tPw);
  };

  const user_test = () => {
    const tId = 'user2', tPw = '12345';
    setId(tId);
    setPasswd(tPw);
    if (saveId) localStorage.setItem('savedId', tId);
    if (savePasswd) localStorage.setItem('savedPasswd', tPw);
  };

  return (
    <>
      {sw ? (
        <div>
          회원 로그인 성공 했습니다.<br/>
          <Link to="/">메인 이동</Link>
        </div>
      ) : (
        <>
          {/* <h3>회원 로그인</h3> */}
          <form onSubmit={send} style={{ margin:'10px auto', width:'30%', textAlign:'left' }}>
            <div className="mb-3 mt-3">
              <label className="form-label">아이디:</label>
              <input
                type="text"
                className="form-control"
                id="id"
                placeholder="아이디"
                autoFocus
                value={id}
                onChange={idChange}
                onKeyDown={e => enter_chk(e, 'passwd')}
              />
            </div>

            <div className="mb-3 form-check">
              <input
                type="checkbox"
                className="form-check-input"
                id="saveId"
                checked={saveId}
                onChange={onSaveIdToggle}
              />
              <label className="form-check-label" htmlFor="saveId">아이디 저장</label>
            </div>

            <div className="mb-3">
              <label className="form-label">패스워드:</label>
              <input
                type="password"
                className="form-control"
                id="passwd"
                placeholder="패스워드"
                value={passwd}
                onChange={passwdChange}
                onKeyDown={e => enter_chk(e, 'btnSend')}
              />
            </div>

            <div className="mb-3 form-check">
              <input
                type="checkbox"
                className="form-check-input"
                id="savePasswd"
                checked={savePasswd}
                onChange={onSavePwToggle}
              />
              <label className="form-check-label" htmlFor="savePasswd">패스워드 저장</label>
            </div>

            <div style={{ textAlign:'center' }}>
              <button id="btnSend" type="submit" className="btn btn-primary" style={{ marginRight:'10px' }}>
                로그인
              </button>
              <button id="btnTest" type="button" className="btn btn-secondary" onClick={user_test}>
                테스트 계정
              </button>
            </div>
          </form>
        </>
      )}
    </>
  );
}

export default MemberLogin;
