import React, { useState, useContext,useEffect } from 'react';
import '../App.css';
import { Link, useNavigate } from 'react-router-dom';
import { GlobalContext } from '../components/GlobalContext';

import {getIP, enter_chk, formatDateTime} from '../components/Tool';

function Notice_Create() {
  const [title, setTitle] = useState('');
  const [content, setContent] = useState('');
  const { sw, setSw, staff_uuid, setStaff_uuid } = useContext(GlobalContext); // 전역 변수

  const titleChange = (e) => { setTitle(e.target.value); }
  const contentChange = (e) => { setContent(e.target.value); }

  const test = () => {
    setTitle('시스템 부하 발생');
    setContent('현재 조치중입니다.\n예상 소요 시간: 30분');
  }

  const navigator = useNavigate(); // useNavigate Hook 사용, redirect 기능

  // submit 처리
  const send = (event) => {
    fetch(`http://${getIP()}:9093/api/notice/create`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        notice_title: title,
        notice_content: content,
        staff_uuid: staff_uuid,
        rdate: formatDateTime(new Date())
      })
    })
    .then(result => result.json()) // Spring Boot -> JSON
    .then(result => {
      // console.log('->', result);
      if (result.staff_uuid > 0) {
        navigator('/notice/notice_all') // navigator Hook을 이용한 주소 이동,redirect
      } else {
        alert('공지사항 등록에 실패했습니다. \n 다시 시도해주세요.');
      }
    })
    .catch(err => console.error(err)) // 통신 에러

    event.preventDefault(); // submit 기능 삭제
  }

  return (
    <>
      {sw === false ? (
        <div>
          관리자만 등록 할 수 있습니다. <br></br>
          <Link to="/employee/login">관리자 로그인</Link>
        </div>
      ) : (
        <>
          <h3>긴급 공지 사항 등록</h3>
          <form onSubmit={send} style={{margin: '10px auto', width: '50%', textAlign: 'left'}}>
            {/* mb-3: margin bottom 16x, mt-3: margin top 16px */}
            <div className="mb-3 mt-3"> 
              <label className="form-label">제목:</label>
              <input type="text" className="form-control" id="title" placeholder="제목" name="title" autoFocus='autoFocus' 
                     onKeyDown={e => enter_chk(e, 'content')} onChange={titleChange} value={title} />
            </div>
            <div className="mb-3">
              <label className="form-label">내용:</label>
              <textarea className="form-control" id="content" placeholder="내용" name="content" 
                        onChange={contentChange} value={content} style={{width: "100%", height: "300px"}} />
            </div>
            <div style={{textAlign: 'center'}}>
              <button id='btnSend' type="submit" className="btn btn-primary" style={{marginRight: '10px'}}>등록</button>  
              <button id='btnTest' type="button" className="btn btn-primary" onClick={test}>테스트 내용</button>
            </div>
          </form>
        </>
      )}
    </>
  )
}

export default Notice_Create;