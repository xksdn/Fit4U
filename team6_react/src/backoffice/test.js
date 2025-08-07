import React, { useState, useEffect, useRef, useContext } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { GlobalContext } from '../components/GlobalContext';
import {
  Plus, MessageCircle, Dumbbell, UtensilsCrossed,
  Trash2, Save, X, CheckCircle, Circle, Search, Filter
} from 'lucide-react';
import dayjs from 'dayjs';
import axios from "axios";
import { toast } from 'react-toastify';
import {getIP} from '../components/Tool';

// 스타일 컴포넌트들
const Container = ({ children }) => (
  <div style={{
    minHeight: '100vh',
    background: 'linear-gradient(180deg, #ffffff 0%, #f0f4ff 50%, #f3e8ff 100%)',
    fontFamily: 'system-ui, -apple-system, sans-serif'
  }}>
    {children}
  </div>
);

const PageWrapper = ({ children }) => (
  <div style={{
    maxWidth: '1200px',
    margin: '0 auto',
    padding: '2rem'
  }}>
    {children}
  </div>
);

const Header = ({ children }) => (
  <div style={{
    textAlign: 'center',
    marginBottom: '3rem'
  }}>
    {children}
  </div>
);

const Title = ({ children }) => (
  <h1 style={{
    fontSize: '3rem',
    fontWeight: '800',
    background: 'linear-gradient(135deg, #4f46e5, #7c3aed)',
    WebkitBackgroundClip: 'text',
    WebkitTextFillColor: 'transparent',
    backgroundClip: 'text',
    marginBottom: '0.5rem'
  }}>
    {children}
  </h1>
);

const Subtitle = ({ children }) => (
  <p style={{
    color: '#64748b',
    fontSize: '1.125rem',
    margin: 0
  }}>
    {children}
  </p>
);

const TabContainer = ({ children }) => (
  <div style={{
    display: 'flex',
    justifyContent: 'center',
    marginBottom: '2.5rem'
  }}>
    <div style={{
      background: 'rgba(255, 255, 255, 0.8)',
      backdropFilter: 'blur(10px)',
      borderRadius: '1rem',
      padding: '0.75rem',
      display: 'flex',
      gap: '0.5rem',
      boxShadow: '0 10px 25px rgba(0, 0, 0, 0.1)',
      border: '1px solid rgba(255, 255, 255, 0.2)'
    }}>
      {children}
    </div>
  </div>
);

const TabButton = ({ active, onClick, children }) => (
  <button
    onClick={onClick}
    style={{
      padding: '1rem 1.5rem',
      borderRadius: '0.75rem',
      border: 'none',
      fontWeight: active ? '600' : '500',
      display: 'flex',
      alignItems: 'center',
      gap: '0.75rem',
      transition: 'all 0.3s ease',
      cursor: 'pointer',
      fontSize: '0.95rem',
      ...(active ? {
        background: 'linear-gradient(135deg, #4f46e5, #7c3aed)',
        color: 'white',
        boxShadow: '0 4px 15px rgba(79, 70, 229, 0.4)',
        transform: 'scale(1.05)'
      } : {
        background: 'transparent',
        color: '#64748b'
      })
    }}
    onMouseEnter={(e) => {
      if (!active) {
        e.target.style.background = 'rgba(79, 70, 229, 0.1)';
        e.target.style.color = '#4f46e5';
      }
    }}
    onMouseLeave={(e) => {
      if (!active) {
        e.target.style.background = 'transparent';
        e.target.style.color = '#64748b';
      }
    }}
  >
    {children}
  </button>
);

const SearchContainer = ({ children }) => (
  <div style={{
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: '1.5rem',
    gap: '1rem'
  }}>
    {children}
  </div>
);

const SearchInputWrapper = ({ children }) => (
  <div style={{
    position: 'relative',
    flex: 1
  }}>
    {children}
  </div>
);

const SearchInput = ({ value, onChange, placeholder }) => (
  <input
    type="text"
    value={value}
    onChange={onChange}
    placeholder={placeholder}
    style={{
      width: '100%',
      padding: '1rem 1rem 1rem 3rem',
      border: '2px solid #e2e8f0',
      borderRadius: '0.75rem',
      fontSize: '0.95rem',
      background: 'rgba(255, 255, 255, 0.9)',
      backdropFilter: 'blur(5px)',
      transition: 'all 0.2s ease',
      outline: 'none'
    }}
    onFocus={(e) => {
      e.target.style.borderColor = '#4f46e5';
      e.target.style.boxShadow = '0 0 0 3px rgba(79, 70, 229, 0.1)';
    }}
    onBlur={(e) => {
      e.target.style.borderColor = '#e2e8f0';
      e.target.style.boxShadow = 'none';
    }}
  />
);

const SearchIcon = () => (
  <Search 
    size={20} 
    style={{
      position: 'absolute',
      left: '1rem',
      top: '50%',
      transform: 'translateY(-50%)',
      color: '#94a3b8'
    }}
  />
);

const SortContainer = ({ children }) => (
  <div style={{
    display: 'flex',
    alignItems: 'center',
    gap: '0.75rem'
  }}>
    {children}
  </div>
);

const SortButton = ({ active, onClick, children }) => (
  <button
    onClick={onClick}
    style={{
      padding: '0.75rem 1rem',
      borderRadius: '0.75rem',
      border: '2px solid',
      fontSize: '0.875rem',
      fontWeight: '500',
      cursor: 'pointer',
      transition: 'all 0.2s ease',
      ...(active ? {
        background: 'linear-gradient(135deg, #4f46e5, #7c3aed)',
        color: 'white',
        borderColor: 'transparent',
        boxShadow: '0 4px 10px rgba(79, 70, 229, 0.3)'
      } : {
        background: 'rgba(255, 255, 255, 0.9)',
        color: '#64748b',
        borderColor: '#e2e8f0'
      })
    }}
    onMouseEnter={(e) => {
      if (!active) {
        e.target.style.borderColor = '#a78bfa';
        e.target.style.color = '#4f46e5';
      }
    }}
    onMouseLeave={(e) => {
      if (!active) {
        e.target.style.borderColor = '#e2e8f0';
        e.target.style.color = '#64748b';
      }
    }}
  >
    {children}
  </button>
);

const ContentCard = ({ children }) => (
  <div style={{
    background: 'rgba(255, 255, 255, 0.9)',
    backdropFilter: 'blur(10px)',
    borderRadius: '1rem',
    overflow: 'hidden',
    boxShadow: '0 10px 30px rgba(0, 0, 0, 0.1)',
    border: '1px solid rgba(255, 255, 255, 0.2)'
  }}>
    {children}
  </div>
);

const ListItem = ({ children }) => (
  <div style={{
    padding: '0.8rem 1.2rem',
    borderBottom: '1px solid #f1f5f9',
    transition: 'all 0.3s ease',
    cursor: 'pointer'
  }}
  onMouseEnter={(e) => {
    e.currentTarget.style.background = 'linear-gradient(135deg, rgba(79, 70, 229, 0.05), rgba(124, 58, 237, 0.05))';
  }}
  onMouseLeave={(e) => {
    e.currentTarget.style.background = 'transparent';
  }}
  >
    {children}
  </div>
);

const ItemContent = ({ children }) => (
  <div style={{
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'flex-start'
  }}>
    {children}
  </div>
);

const ItemInfo = ({ children }) => (
  <div style={{
    flex: 1,
    marginRight: '1rem',
    textAlign: 'left'
  }}>
    {children}
  </div>
);

const ItemTitle = ({ children }) => (
  <h3 style={{
    fontSize: '1rem',
    fontWeight: '700',
    color: '#1e293b',
    margin: '0 0 0.5rem 0'
  }}>
    {children}
  </h3>
);

const ItemText = ({ children }) => (
  <p style={{
    fontSize: '0.8rem',
    color: '#64748b',
    lineHeight: '1.6',
    margin: '0 0 0.75rem 0'
  }}>
    {children}
  </p>
);

const ItemMeta = ({ children }) => (
  <div style={{
    display: 'flex',
    alignItems: 'center',
    gap: '1rem'
  }}>
    {children}
  </div>
);

const Tag = ({ children, color = '#4f46e5' }) => (
  <span style={{
    background: `${color}20`,
    color: color,
    padding: '0.25rem 0.75rem',
    borderRadius: '9999px',
    fontSize: '0.6rem',
    fontWeight: '500'
  }}>
    {children}
  </span>
);

const DateText = ({ children }) => (
  <span style={{
    color: '#94a3b8',
    fontSize: '0.6rem'
  }}>
    {children}
  </span>
);

const DeleteButton = ({ onClick }) => (
  <button
    onClick={onClick}
    style={{
      color: '#ef4444',
      background: 'transparent',
      border: 'none',
      padding: '0.5rem',
      borderRadius: '0.5rem',
      cursor: 'pointer',
      transition: 'all 0.2s ease'
    }}
    onMouseEnter={(e) => {
      e.target.style.background = '#fef2f2';
      e.target.style.color = '#dc2626';
    }}
    onMouseLeave={(e) => {
      e.target.style.background = 'transparent';
      e.target.style.color = '#ef4444';
    }}
    title="삭제"
  >
    <Trash2 size={18} />
  </button>
);

const EmptyState = ({ message }) => (
  <div style={{
    padding: '4rem 2rem',
    textAlign: 'center'
  }}>
    <div style={{
      width: '6rem',
      height: '6rem',
      margin: '0 auto 1.5rem',
      background: 'linear-gradient(135deg, #f1f5f9, #e2e8f0)',
      borderRadius: '50%',
      display: 'flex',
      alignItems: 'center',
      justifyContent: 'center'
    }}>
      <Circle color="#94a3b8" size={40} />
    </div>
    <p style={{
      color: '#64748b',
      fontSize: '1.125rem',
      fontWeight: '500',
      margin: '0 0 0.5rem 0'
    }}>
      {message}
    </p>
    <p style={{
      color: '#94a3b8',
      fontSize: '0.875rem',
      margin: 0
    }}>
      새로운 항목을 추가해보세요.
    </p>
  </div>
);

const ItemCounter = ({ count }) => (
  <div style={{
    marginTop: '1.5rem',
    textAlign: 'center',
    color: '#64748b'
  }}>
    총 {count}개의 항목이 있습니다.
  </div>
);

// 탭 설정
const tabConfig = [
  { key: 'posts', label: '게시글', icon: MessageCircle, color: '#3b82f6' },
  { key: 'comments', label: '댓글', icon: MessageCircle, color: '#10b981' },
  { key: 'exercise', label: '운동루틴', icon: Dumbbell, color: '#f59e0b' },
  { key: 'diet', label: '식단루틴', icon: UtensilsCrossed, color: '#8b5cf6' }
];

// 메인 컴포넌트
export default function Backoffice() {
  const [activeTab, setActiveTab] = useState('posts');
  const [sortOrder, setSortOrder] = useState('latest');
  const [searchQuery, setSearchQuery] = useState('');

  const [posts, setPosts] = useState([]);
  const [comments, setComments] = useState([]);
  const [exerciseRoutines, setExerciseRoutines] = useState([]);
  const [dietRoutines, setDietRoutines] = useState([]);

  const navigate = useNavigate();
  const alerted = useRef(false);
  const { sw } = useContext(GlobalContext);

  useEffect(() => {

    if (!sw && !alerted.current) {
      alerted.current = true;
      toast.info('로그인이 필요합니다!', { toastId: 'login-toast' });
      navigate('/login');
      return;
    }

    const fetchData = async () => {
      const baseUrl = `http://${getIP()}:9093/api`; 
      try {
        if (activeTab === 'posts') {
          const res = await fetch(`${baseUrl}/backoffice/contents_list?search=${searchQuery}&sort=${sortOrder}`);
          const data = await res.json();
          setPosts(data);
        } else if (activeTab === 'comments') {
          const res = await fetch(`${baseUrl}/backoffice/reply_list?search=${searchQuery}&sort=${sortOrder}`);
          const data = await res.json();
          setComments(data);
        } else if (activeTab === 'exercise') {
          const res = await fetch(`${baseUrl}/backoffice/exercise_list?search=${searchQuery}&sort=${sortOrder}`);
          const data = await res.json();
          setExerciseRoutines(data);
        } else if (activeTab === 'diet') {
          const res = await fetch(`${baseUrl}/backoffice/food_list?search=${searchQuery}&sort=${sortOrder}`);
          const data = await res.json();
          setDietRoutines(data);
        }
      } catch (err) {
        console.error("데이터 불러오기 오류", err);
      }
    };
    fetchData();
  }, [activeTab]);

  const getCurrentList = () => {
    let list;
    switch (activeTab) {
      case 'posts': list = posts; break;
      case 'comments': list = comments; break;
      case 'exercise': list = exerciseRoutines; break;
      case 'diet': list = dietRoutines; break;
      default: list = [];
    }

    if (searchQuery.trim()) {
      list = list.filter(item => (item.author || '').includes(searchQuery));
    }

    if (sortOrder === 'title') {
      list = [...list].sort((a, b) => (a.title || a.content).localeCompare(b.title || b.content));
    } else {
      list = [...list].sort((a, b) => new Date(b.date) - new Date(a.date));
    }

    return list;
  };

  const deleteItem = async (id) => {
    const urlMap = {
      posts: `http://${getIP()}:9093/api/backoffice/contents/${id}`,
      comments: `http://${getIP()}:9093/api/backoffice/reply/${id}`,
      exercise: `http://${getIP()}:9093/api/backoffice/exercise/${id}`,
      diet: `http://${getIP()}:9093/api/backoffice/food/${id}`
    };

    const url = urlMap[activeTab];
    if (!url) return;

    if (!window.confirm("정말 삭제하시겠습니까?")) return;

    try {
      await axios.delete(url);
      alert("삭제 완료");

      // ✅ activeTab 기준으로 해당 상태만 갱신
      switch (activeTab) {
        case 'posts':
          setPosts(prev => prev.filter(item => item.id !== id));
          break;
        case 'comments':
          setComments(prev => prev.filter(item => item.id !== id));
          break;
        case 'exercise':
          setExerciseRoutines(prev => prev.filter(item => item.id !== id));
          break;
        case 'diet':
          setDietRoutines(prev => prev.filter(item => item.id !== id));
          break;
        default:
          break;
      }

    } catch (e) {
      console.error(e);
      alert("삭제 실패");
    }
  };

  const getEmptyMessage = () => {
    switch (activeTab) {
      case 'posts': return '등록된 게시글이 없습니다.';
      case 'comments': return '등록된 댓글이 없습니다.';
      case 'exercise': return '등록된 운동 루틴이 없습니다.';
      case 'diet': return '등록된 식단 루틴이 없습니다.';
      default: return '항목이 없습니다.';
    }
  };

  const renderItemContent = (item) => {
    const currentTab = tabConfig.find(tab => tab.key === activeTab);
    
    switch (activeTab) {
      case 'posts':
        return (
          <ItemInfo>
            <ItemTitle>{item.title}</ItemTitle>
            <ItemText>{item.summary}</ItemText>
            <ItemMeta>
              <Tag color={currentTab.color}>{item.author}</Tag>
              <DateText>{dayjs(item.rdate).format('YYYY-MM-DD')}</DateText>
            </ItemMeta>
          </ItemInfo>
        );
      case 'comments':
        return (
          <ItemInfo>
            <ItemTitle>{item.title}</ItemTitle>
            <ItemText>{item.content}</ItemText>
            <ItemMeta>
              <Tag color={currentTab.color}>{item.author}</Tag>
              <DateText>{dayjs(item.rdate).format('YYYY-MM-DD')}</DateText>
            </ItemMeta>
          </ItemInfo>
        );
      case 'exercise':
        return (
          <ItemInfo>
            <ItemTitle>{item.routine_name}</ItemTitle>
            <ItemMeta>
              <Tag color={currentTab.color}>{item.author}</Tag>
              <DateText>{item.edate}</DateText>
            </ItemMeta>
          </ItemInfo>
        );
      case 'diet':
        return (
          <ItemInfo>
            <ItemTitle>{item.food_name}</ItemTitle>
            <ItemMeta>
              <Tag color={currentTab.color}>{item.author}</Tag>
              <DateText>{item.food_date}</DateText>
            </ItemMeta>
          </ItemInfo>
        );
      default:
        return null;
    }
  };

  const currentList = getCurrentList();

  return (
    <Container>
      <PageWrapper>
        <Header>
          <Title>백오피스 관리 시스템</Title>
          <Subtitle>통합 콘텐츠 관리 대시보드</Subtitle>
        </Header>

        <TabContainer>
          {tabConfig.map(({ key, label, icon: Icon }) => (
            <TabButton 
              key={key}
              active={activeTab === key}
              onClick={() => setActiveTab(key)}
            >
              <Icon size={20} />
              <span>{label}</span>
              {activeTab === key && (
                <div style={{
                  width: '8px',
                  height: '8px',
                  background: 'white',
                  borderRadius: '50%',
                  animation: 'pulse 2s infinite'
                }} />
              )}
            </TabButton>
          ))}
        </TabContainer>

        <SearchContainer>
          <SearchInputWrapper>
            <SearchIcon />
            <SearchInput
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              placeholder="작성자로 검색하세요..."
            />
          </SearchInputWrapper>
          
          {(activeTab === 'posts' || activeTab === 'exercise' || activeTab === 'diet' || activeTab === 'comments') && (
            <SortContainer>
              <Filter size={20} style={{ color: '#94a3b8' }} />
              <SortButton 
                active={sortOrder === 'latest'}
                onClick={() => setSortOrder('latest')}
              >
                최신순
              </SortButton>
              <SortButton 
                active={sortOrder === 'title'}
                onClick={() => setSortOrder('title')}
              >
                제목순
              </SortButton>
            </SortContainer>
          )}
        </SearchContainer>

        <ContentCard>
          {currentList.length === 0 ? (
            <EmptyState message={getEmptyMessage()} />
          ) : (
            <div>
              {currentList.map((item, index) => (
                <ListItem key={item.id || index}>
                  <ItemContent>
                    {renderItemContent(item)}
                    <DeleteButton onClick={() => deleteItem(item.id, item.type)} />
                  </ItemContent>
                </ListItem>
              ))}
            </div>
          )}
        </ContentCard>
        
        {currentList.length > 0 && (
          <ItemCounter count={currentList.length} />
        )}
      </PageWrapper>
    </Container>
  );
}