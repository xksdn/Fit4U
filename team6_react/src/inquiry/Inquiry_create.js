import React, { useState, useContext } from 'react';
import '../App.css';
import { Link, useNavigate } from 'react-router-dom';
import { GlobalContext } from '../components/GlobalContext';
import { getIP, enter_chk } from '../components/Tool';

function Inquiry_Create() {
  const [title, setTitle] = useState('');
  const [content, setContent] = useState('');
  const [category, setCategory] = useState('기타'); // 카테고리 기본값(예시)
  const { sw } = useContext(GlobalContext);

  const titleChange = (e) => setTitle(e.target.value);
  const contentChange = (e) => setContent(e.target.value);
  const categoryChange = (e) => setCategory(e.target.value);

  const test = () => {
    setTitle('문의 테스트');
    setContent('문의 내용 예시입니다.\n더 자세한 내용을 입력해주세요.');
    setCategory('결제');
  };

  const navigate = useNavigate();

  // submit 처리
  const send = (event) => {
    event.preventDefault(); // form submit 방지
    const member_uuid = sessionStorage.getItem('member_uuid');
    if (!member_uuid) {
      alert('로그인이 필요합니다!');
      navigate('/member/login');
      return;
    }

    fetch(`http://${getIP()}:9093/api/inquiry/inquiry_create`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        member_uuid: member_uuid,
        title: title,
        content: content,
        category: category,
        status: '대기',
        is_deleted: 'N'
      })
    })
      .then(result => result.json())
      .then(result => {
        // 문의 등록 성공 시 페이지 이동
        if (result.inquiry_id > 0) {
          navigate('/inquiry/my');
        } else {
          alert('문의 등록에 실패했습니다.\n다시 시도해주세요.');
        }
      })
      .catch(err => console.error(err));
  };

  return (
    <>
      {sw === false ? (
        <div>
          회원만 문의를 등록할 수 있습니다. <br />
          <Link to="/member/login">회원 로그인</Link>
        </div>
      ) : (
        <>
          <h3>문의사항 등록</h3>
          <form onSubmit={send} style={{ margin: '10px auto', width: '50%', textAlign: 'left' }}>
            <div className="mb-3 mt-3">
              <label className="form-label">제목:</label>
              <input type="text" className="form-control" id="title" placeholder="제목" name="title"
                autoFocus onKeyDown={e => enter_chk(e, 'content')}
                onChange={titleChange} value={title} />
            </div>
            <div className="mb-3">
              <label className="form-label">카테고리:</label>
              <select className="form-control" id="category" value={category} onChange={categoryChange}>
                <option value="기타">기타</option>
                <option value="결제">결제</option>
                <option value="회원정보">회원정보</option>
                <option value="이용문의">이용문의</option>
              </select>
            </div>
            <div className="mb-3">
              <label className="form-label">내용:</label>
              <textarea className="form-control" id="content" placeholder="내용" name="content"
                onChange={contentChange} value={content} style={{ width: "100%", height: "300px" }} />
            </div>
            <div style={{ textAlign: 'center' }}>
              <button id='btnSend' type="submit" className="btn btn-primary" style={{ marginRight: '10px' }}>등록</button>
              <button id='btnTest' type="button" className="btn btn-primary" onClick={test}>테스트 내용</button>
            </div>
          </form>
        </>
      )}
    </>
  );
}

export default Inquiry_Create;
