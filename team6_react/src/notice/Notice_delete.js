
import '../App.css';

import React, { useState, useContext, useEffect } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { GlobalContext } from '../components/GlobalContext';

import {getIP} from '../components/Tool';

function Notice_delete() {
  const [title, setTitle] = useState('');
  const [content, setContent] = useState('');
  const { sw, setSw } = useContext(GlobalContext); // 전역 변수

  const navigate = useNavigate(); // useNavigate Hook 사용

  const {notice_uuid} = useParams(); // useParams Hook 사용, URL parameter 추출 가능
  const [loading, setLoading] = useState(true); // 데이터 로딩 상태
  const [data, setData] = useState(null);

  useEffect(() => {
    fetch(`http://${getIP()}:9093/api/notice/read/${notice_uuid}`, {
      method: 'GET'
    // headers: {
    //   'Content-Type': 'application/json'
    // },
    // body: JSON.stringify({
    //   title: title,
    //   content: content,
    //   cnt: 0,
    //   rdate: formattedRdate
    // })
    })
    .then(result => {
      if (!result.ok) {
        alert('데이터 가져오기를 실패했습니다.');
        navigate('/notice/Notice_all') // useNavigate Hook을 이용한 주소 이동
      }
      return result.json();
    })
    .then(result => {
      console.log('-> result:', result.notice_uuid);
      setData(result);
      setTitle(result.notice_title);
      setContent(result.notice_content);
      setLoading(false); // 로딩 완료
    })
    .catch(err => console.error(err)) // 통신 에러

  }, [notice_uuid]); // [notice_uuid]: notice_uuid 값 변경시 실행

  if (loading) {
    return <div>Loading...</div>; // 로딩 중 표시
  }

  const send = (event) => {
    fetch(`http://${getIP()}:9093/api/notice/delete/${notice_uuid}`, {
      method: 'DELETE'
      // headers: {
      //   'Content-Type': 'application/json'
      // },
      // body: JSON.stringify({
      //   title: title,
      //   content: content,
      //   cnt: 0,
      //   rdate: formattedRdate
      // })
    })
    .then(result => {
      console.log('->', result);
      if (result.ok) {
        alert('공지사항을 삭제 했습니다.');
        navigate('/notice/notice_all') // useNavigate Hook을 이용한 주소 이동
      } else {
        alert('공지사항 삭제에 실패했습니다. \n 다시 시도해주세요.');
      }
    })
    .catch(err => console.error(err)) // 통신 에러

    event.preventDefault(); // submit 기능 삭제
  }

  const notice_all = () => {
    navigate('/notice/notice_all');
  }

  return (
    <>
      {sw === false ? (
        <div>
          관리자만 삭제 할 수 있습니다. <br></br>
          <Link to="/employee/login">관리자 로그인</Link>
        </div>
      ) : (
        <>
          <h3>공지 사항 삭제</h3>

          <h4>{data.rdate} {data.notice_title}</h4>
          <div>
          {data.notice_content.split('\n').map((line, index) => (
              <React.Fragment key={index}> {/* 특별한 태그를 사용하지 않고 출력 결과 그룹화 설정 필요시 사용 */}
                {line}
                <br />
              </React.Fragment>
            ))} 
          </div>

          <form onSubmit={send} style={{margin: '10px auto', width: '50%', textAlign: 'left'}}>
            <div style={{textAlign: 'center'}}>
              <button id='btnSend' type="submit" className="btn btn-primary" 
                      style={{marginRight: '5px'}}>삭제</button>  
              <button id='btnCancel' type="button" className="btn btn-primary" 
                      onClick={notice_all}>취소</button>
            </div>
          </form>
        </>
      )}
    </>
  )
}

export default Notice_delete;