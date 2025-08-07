import logo from './logo.svg';
import './App.css';
import { Routes, Route } from 'react-router-dom';
import { getCopyright } from './components/Tool';
import { ToastContainer, toast } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';


import Menu from './components/Menu';
import Home from './components/Home';
import Info from './components/Info';
import EmployeeLogin from './staff/EmployeeLogin_LocalStorage';
import EmployeeLogout from './staff/EmployeeLogout';
import Notice_all from './notice/Notice_all';
import Notice_create from './notice/Notice_create';
import MemberLogin from './member/MemberLogin_LocalStorage';
import MemberLogout from './member/MemberLogout';
import LoginPage from './LoginPage';
import Notice_read from './notice/Notice_read';
import Notice_update from './notice/Notice_update';
import Notice_delete from './notice/Notice_delete';
import Backoffice from './backoffice/test';
import Member_inquiry_list from './inquiry/Member_inquiry_list';
import Staff_inquiry_list from './inquiry/Staff_inquiry_list';
import Inquiry_Create from './inquiry/Inquiry_create';
import Inquiry_delete from './inquiry/Inquiry_delete';
import Inquiry_update from './inquiry/Inquiry_update';
import Inquiry_Read from './inquiry/Inquiry_read';
import Inquiry_answer from './inquiry/Inquiry_answer';
import FindGym from './findGym/Find_Gym';

function App() {
  return (
    <div className="App">
      <Menu /> {/* Menu 컴포넌트 사용 */}
      {/* <hr /> */}
      <ToastContainer />
      <Routes>
        <Route path="/" element={<Home />} /> {/* <Link to="/"> */}
        <Route path="/employee/login" element={<EmployeeLogin />} /> {/* <Link to="/employee/login"> */}
        <Route path="/employee/logout" element={<EmployeeLogout />} /> {/* <Link to="/employee/logout"> */}
        <Route path="/info" element={<Info />} /> {/* <Link to="/info"> */}
        <Route path="/member/login" element={<MemberLogin />} /> {/* <Link to="/employee/login"> */}
        <Route path="/member/logout" element={<MemberLogout />} /> {/* <Link to="/employee/logout"> */}
        <Route path="/login" element={<LoginPage />} />
        <Route path="/notice/notice_all" element={<Notice_all/>} /> {/* <Link to="/notice/notice_all"> */}
        <Route path="/notice/create" element={<Notice_create/>}/>
        <Route path="/notice/read/:notice_uuid" element={<Notice_read/>}/>
        <Route path="/notice/update/:notice_uuid" element={<Notice_update/>}/>
        <Route path="/notice/delete/:notice_uuid" element={<Notice_delete/>}/>
        <Route path="/backoffice/test" element={<Backoffice/>}/>
        <Route path='/inquiry/my' element={<Member_inquiry_list />} />
        <Route path='/inquiry/list_all' element={<Staff_inquiry_list />} />
        <Route path='/inquiry/create' element={<Inquiry_Create />} />
        <Route path='/inquiry/delete/:inquiry_id' element={<Inquiry_delete />} />
        <Route path='/inquiry/update/:inquiry_id' element={<Inquiry_update />} />
        <Route path='/inquiry/read/:inquiry_id' element={<Inquiry_Read />} />
        <Route path='/inquiry/answer/:inquiry_id' element={<Inquiry_answer />} />
        <Route path='/findGym' element={<FindGym/>} />
      </Routes>
      {/* <hr /> */}
      {/* <div style={{textAlign: 'center', margin: '20px 0px'}}>{getCopyright()}</div> */}
    </div>
  );
}

export default App;
