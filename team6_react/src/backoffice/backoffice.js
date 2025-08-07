import { useState } from 'react';
import { Plus, MessageCircle, Dumbbell, UtensilsCrossed, Trash2, Edit3, Save, X, CheckCircle, Circle } from 'lucide-react';

export default function ContentManagementSite() {
  const [activeTab, setActiveTab] = useState('posts');
  
  // 게시글 상태
  const [posts, setPosts] = useState([
    {
      id: 1,
      title: 'React 학습 가이드',
      content: 'React의 기본 개념부터 고급 기능까지 단계별로 학습하는 방법을 소개합니다.',
      date: '2024-07-28',
      author: '김개발'
    },
    {
      id: 2,
      title: 'JavaScript ES6+ 특징',
      content: '화살표 함수, 구조 분해 할당, async/await 등 최신 JavaScript 문법을 알아봅시다.',
      date: '2024-07-27',
      author: '이코딩'
    },
    {
      id: 3,
      title: 'CSS Grid 완벽 가이드',
      content: 'CSS Grid를 활용한 현대적인 레이아웃 설계 방법을 배워보세요.',
      date: '2024-07-26',
      author: '박디자인'
    }
  ]);

  // 댓글 상태
  const [comments, setComments] = useState([
    {
      id: 1,
      postId: 1,
      author: '김철수',
      content: '정말 유용한 정보네요! 초보자에게 많은 도움이 됩니다.',
      date: '2024-07-28'
    },
    {
      id: 2,
      postId: 1,
      author: '이영희',
      content: 'React 공부하는데 참고하겠습니다.',
      date: '2024-07-28'
    },
    {
      id: 3,
      postId: 2,
      author: '박민수',
      content: 'ES6 문법 정리가 잘 되어있네요.',
      date: '2024-07-27'
    }
  ]);

  // 운동 루틴 상태
  const [workoutRoutines, setWorkoutRoutines] = useState([
    {
      id: 1,
      name: '아침 조깅',
      duration: '30분',
      intensity: '중간',
      completed: true,
      date: '2024-07-29'
    },
    {
      id: 2,
      name: '근력 운동',
      duration: '45분',
      intensity: '높음',
      completed: false,
      date: '2024-07-29'
    },
    {
      id: 3,
      name: '요가',
      duration: '20분',
      intensity: '낮음',
      completed: true,
      date: '2024-07-28'
    },
    {
      id: 4,
      name: '수영',
      duration: '40분',
      intensity: '중간',
      completed: false,
      date: '2024-07-28'
    }
  ]);

  // 식단 루틴 상태
  const [dietRoutines, setDietRoutines] = useState([
    {
      id: 1,
      meal: '아침',
      food: '오트밀, 바나나, 우유',
      calories: 350,
      completed: true,
      date: '2024-07-29'
    },
    {
      id: 2,
      meal: '점심',
      food: '현미밥, 닭가슴살, 브로콜리',
      calories: 450,
      completed: true,
      date: '2024-07-29'
    },
    {
      id: 3,
      meal: '저녁',
      food: '연어, 퀴노아, 샐러드',
      calories: 400,
      completed: false,
      date: '2024-07-29'
    },
    {
      id: 4,
      meal: '간식',
      food: '견과류, 요거트',
      calories: 200,
      completed: false,
      date: '2024-07-29'
    }
  ]);

  // 편집 상태
  const [editingItem, setEditingItem] = useState(null);
  const [editingType, setEditingType] = useState('');

  // 새 항목 폼 상태
  const [showNewForm, setShowNewForm] = useState(false);
  const [newItem, setNewItem] = useState({});

  // 초기화 함수
  const resetNewItem = (type) => {
    switch(type) {
      case 'posts':
        return { title: '', content: '', author: '' };
      case 'comments':
        return { postId: posts[0]?.id || 1, author: '', content: '' };
      case 'workouts':
        return { name: '', duration: '', intensity: '중간' };
      case 'diet':
        return { meal: '아침', food: '', calories: '' };
      default:
        return {};
    }
  };

  // 항목 추가 함수
  const addItem = () => {
    const today = new Date().toISOString().split('T')[0];
    
    switch(activeTab) {
      case 'posts':
        if (newItem.title && newItem.content && newItem.author) {
          setPosts([{ id: Date.now(), ...newItem, date: today }, ...posts]);
        }
        break;
      case 'comments':
        if (newItem.author && newItem.content) {
          setComments([{ id: Date.now(), ...newItem, date: today }, ...comments]);
        }
        break;
      case 'workouts':
        if (newItem.name && newItem.duration) {
          setWorkoutRoutines([{ id: Date.now(), ...newItem, completed: false, date: today }, ...workoutRoutines]);
        }
        break;
      case 'diet':
        if (newItem.food && newItem.calories) {
          setDietRoutines([{ id: Date.now(), ...newItem, completed: false, date: today }, ...dietRoutines]);
        }
        break;
    }
    
    setNewItem(resetNewItem(activeTab));
    setShowNewForm(false);
  };

  // 항목 삭제 함수
  const deleteItem = (id) => {
    switch(activeTab) {
      case 'posts':
        setPosts(posts.filter(item => item.id !== id));
        setComments(comments.filter(comment => comment.postId !== id));
        break;
      case 'comments':
        setComments(comments.filter(item => item.id !== id));
        break;
      case 'workouts':
        setWorkoutRoutines(workoutRoutines.filter(item => item.id !== id));
        break;
      case 'diet':
        setDietRoutines(dietRoutines.filter(item => item.id !== id));
        break;
    }
  };

  // 완료 상태 토글
  const toggleComplete = (id) => {
    if (activeTab === 'workouts') {
      setWorkoutRoutines(workoutRoutines.map(item => 
        item.id === id ? { ...item, completed: !item.completed } : item
      ));
    } else if (activeTab === 'diet') {
      setDietRoutines(dietRoutines.map(item => 
        item.id === id ? { ...item, completed: !item.completed } : item
      ));
    }
  };

  // 현재 목록 가져오기
  const getCurrentList = () => {
    switch(activeTab) {
      case 'posts': return posts;
      case 'comments': return comments;
      case 'workouts': return workoutRoutines;
      case 'diet': return dietRoutines;
      default: return [];
    }
  };

  // 탭 시작 시 폼 초기화
  const handleTabChange = (tab) => {
    setActiveTab(tab);
    setShowNewForm(false);
    setEditingItem(null);
    setNewItem(resetNewItem(tab));
  };

  const handleShowNewForm = () => {
    setNewItem(resetNewItem(activeTab));
    setShowNewForm(true);
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-50 to-blue-50">
      <div className="container mx-auto px-4 py-8">
        <h1 className="text-4xl font-bold text-center mb-8 text-gray-800">
          라이프 관리 시스템
        </h1>

        {/* 탭 네비게이션 */}
        <div className="flex justify-center mb-8">
          <div className="bg-white rounded-xl shadow-lg p-2 flex gap-1">
            {[
              { key: 'posts', label: '게시글', icon: MessageCircle },
              { key: 'comments', label: '댓글', icon: MessageCircle },
              { key: 'workouts', label: '운동루틴', icon: Dumbbell },
              { key: 'diet', label: '식단루틴', icon: UtensilsCrossed }
            ].map(({ key, label, icon: Icon }) => (
              <button
                key={key}
                onClick={() => handleTabChange(key)}
                className={`px-4 py-3 rounded-lg font-medium transition-all duration-200 flex items-center gap-2 ${
                  activeTab === key
                    ? 'bg-blue-500 text-white shadow-md transform scale-105'
                    : 'text-gray-600 hover:text-blue-500 hover:bg-blue-50'
                }`}
              >
                <Icon size={18} />
                {label}
              </button>
            ))}
          </div>
        </div>

        <div className="max-w-6xl mx-auto">
          {/* 헤더 */}
          <div className="flex justify-between items-center mb-6">
            <h2 className="text-2xl font-bold text-gray-800">
              {activeTab === 'posts' && '게시글 목록'}
              {activeTab === 'comments' && '댓글 목록'}
              {activeTab === 'workouts' && '운동 루틴 목록'}
              {activeTab === 'diet' && '식단 루틴 목록'}
            </h2>
            <button
              onClick={handleShowNewForm}
              className="bg-blue-500 hover:bg-blue-600 text-white px-4 py-2 rounded-lg flex items-center gap-2 transition-all duration-200 hover:shadow-lg"
            >
              <Plus size={20} />
              추가하기
            </button>
          </div>

          {/* 새 항목 추가 폼 */}
          {showNewForm && (
            <div className="bg-white rounded-xl shadow-lg p-6 mb-6 border border-gray-100">
              <h3 className="text-lg font-semibold mb-4 text-gray-800">
                새 {activeTab === 'posts' ? '게시글' : activeTab === 'comments' ? '댓글' : activeTab === 'workouts' ? '운동루틴' : '식단루틴'} 추가
              </h3>
              
              {/* 게시글 폼 */}
              {activeTab === 'posts' && (
                <div className="space-y-4">
                  <input
                    type="text"
                    placeholder="제목"
                    value={newItem.title || ''}
                    onChange={(e) => setNewItem({ ...newItem, title: e.target.value })}
                    className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  />
                  <input
                    type="text"
                    placeholder="작성자"
                    value={newItem.author || ''}
                    onChange={(e) => setNewItem({ ...newItem, author: e.target.value })}
                    className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  />
                  <textarea
                    placeholder="내용"
                    value={newItem.content || ''}
                    onChange={(e) => setNewItem({ ...newItem, content: e.target.value })}
                    rows={4}
                    className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  />
                </div>
              )}

              {/* 댓글 폼 */}
              {activeTab === 'comments' && (
                <div className="space-y-4">
                  <select
                    value={newItem.postId || ''}
                    onChange={(e) => setNewItem({ ...newItem, postId: parseInt(e.target.value) })}
                    className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  >
                    {posts.map(post => (
                      <option key={post.id} value={post.id}>{post.title}</option>
                    ))}
                  </select>
                  <input
                    type="text"
                    placeholder="작성자"
                    value={newItem.author || ''}
                    onChange={(e) => setNewItem({ ...newItem, author: e.target.value })}
                    className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  />
                  <textarea
                    placeholder="댓글 내용"
                    value={newItem.content || ''}
                    onChange={(e) => setNewItem({ ...newItem, content: e.target.value })}
                    rows={3}
                    className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  />
                </div>
              )}

              {/* 운동 루틴 폼 */}
              {activeTab === 'workouts' && (
                <div className="space-y-4">
                  <input
                    type="text"
                    placeholder="운동 이름"
                    value={newItem.name || ''}
                    onChange={(e) => setNewItem({ ...newItem, name: e.target.value })}
                    className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  />
                  <input
                    type="text"
                    placeholder="운동 시간 (예: 30분)"
                    value={newItem.duration || ''}
                    onChange={(e) => setNewItem({ ...newItem, duration: e.target.value })}
                    className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  />
                  <select
                    value={newItem.intensity || '중간'}
                    onChange={(e) => setNewItem({ ...newItem, intensity: e.target.value })}
                    className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  >
                    <option value="낮음">낮음</option>
                    <option value="중간">중간</option>
                    <option value="높음">높음</option>
                  </select>
                </div>
              )}

              {/* 식단 루틴 폼 */}
              {activeTab === 'diet' && (
                <div className="space-y-4">
                  <select
                    value={newItem.meal || '아침'}
                    onChange={(e) => setNewItem({ ...newItem, meal: e.target.value })}
                    className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  >
                    <option value="아침">아침</option>
                    <option value="점심">점심</option>
                    <option value="저녁">저녁</option>
                    <option value="간식">간식</option>
                  </select>
                  <input
                    type="text"
                    placeholder="음식 메뉴"
                    value={newItem.food || ''}
                    onChange={(e) => setNewItem({ ...newItem, food: e.target.value })}
                    className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  />
                  <input
                    type="number"
                    placeholder="칼로리"
                    value={newItem.calories || ''}
                    onChange={(e) => setNewItem({ ...newItem, calories: parseInt(e.target.value) })}
                    className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  />
                </div>
              )}

              <div className="flex gap-2 mt-4">
                <button
                  onClick={addItem}
                  className="bg-green-500 hover:bg-green-600 text-white px-4 py-2 rounded-lg flex items-center gap-2 transition-colors"
                >
                  <Save size={16} />
                  저장
                </button>
                <button
                  onClick={() => setShowNewForm(false)}
                  className="bg-gray-500 hover:bg-gray-600 text-white px-4 py-2 rounded-lg flex items-center gap-2 transition-colors"
                >
                  <X size={16} />
                  취소
                </button>
              </div>
            </div>
          )}

          {/* 목록 */}
          <div className="bg-white rounded-xl shadow-lg overflow-hidden">
            {getCurrentList().length === 0 ? (
              <div className="p-8 text-center text-gray-500">
                아직 항목이 없습니다. 첫 번째 항목을 추가해보세요!
              </div>
            ) : (
              <div className="divide-y divide-gray-100">
                {getCurrentList().map((item, index) => (
                  <div key={item.id} className="p-4 hover:bg-gray-50 transition-colors">
                    <div className="flex items-center justify-between">
                      <div className="flex-1">
                        {/* 게시글 표시 */}
                        {activeTab === 'posts' && (
                          <div>
                            <div className="flex items-center gap-3 mb-2">
                              <span className="bg-blue-100 text-blue-800 text-xs px-2 py-1 rounded-full font-medium">
                                #{index + 1}
                              </span>
                              <h3 className="font-semibold text-gray-800">{item.title}</h3>
                            </div>
                            <p className="text-gray-600 text-sm mb-2">{item.content}</p>
                            <div className="flex items-center gap-4 text-xs text-gray-500">
                              <span>작성자: {item.author}</span>
                              <span>날짜: {item.date}</span>
                              <span>댓글: {comments.filter(c => c.postId === item.id).length}개</span>
                            </div>
                          </div>
                        )}

                        {/* 댓글 표시 */}
                        {activeTab === 'comments' && (
                          <div>
                            <div className="flex items-center gap-3 mb-2">
                              <span className="bg-green-100 text-green-800 text-xs px-2 py-1 rounded-full font-medium">
                                #{index + 1}
                              </span>
                              <span className="text-sm text-gray-600">
                                게시글: {posts.find(p => p.id === item.postId)?.title || '삭제된 게시글'}
                              </span>
                            </div>
                            <p className="text-gray-800 mb-2">{item.content}</p>
                            <div className="flex items-center gap-4 text-xs text-gray-500">
                              <span>작성자: {item.author}</span>
                              <span>날짜: {item.date}</span>
                            </div>
                          </div>
                        )}

                        {/* 운동 루틴 표시 */}
                        {activeTab === 'workouts' && (
                          <div>
                            <div className="flex items-center gap-3 mb-2">
                              <button
                                onClick={() => toggleComplete(item.id)}
                                className="text-blue-500 hover:text-blue-700"
                              >
                                {item.completed ? <CheckCircle size={20} /> : <Circle size={20} />}
                              </button>
                              <h3 className={`font-semibold ${item.completed ? 'text-gray-400 line-through' : 'text-gray-800'}`}>
                                {item.name}
                              </h3>
                            </div>
                            <div className="flex items-center gap-4 text-sm text-gray-600 ml-8">
                              <span>시간: {item.duration}</span>
                              <span className={`px-2 py-1 rounded text-xs ${
                                item.intensity === '높음' ? 'bg-red-100 text-red-800' :
                                item.intensity === '중간' ? 'bg-yellow-100 text-yellow-800' :
                                'bg-green-100 text-green-800'
                              }`}>
                                {item.intensity}
                              </span>
                              <span>날짜: {item.date}</span>
                            </div>
                          </div>
                        )}

                        {/* 식단 루틴 표시 */}
                        {activeTab === 'diet' && (
                          <div>
                            <div className="flex items-center gap-3 mb-2">
                              <button
                                onClick={() => toggleComplete(item.id)}
                                className="text-blue-500 hover:text-blue-700"
                              >
                                {item.completed ? <CheckCircle size={20} /> : <Circle size={20} />}
                              </button>
                              <span className={`px-2 py-1 rounded text-xs font-medium ${
                                item.meal === '아침' ? 'bg-yellow-100 text-yellow-800' :
                                item.meal === '점심' ? 'bg-orange-100 text-orange-800' :
                                item.meal === '저녁' ? 'bg-purple-100 text-purple-800' :
                                'bg-pink-100 text-pink-800'
                              }`}>
                                {item.meal}
                              </span>
                              <h3 className={`font-semibold ${item.completed ? 'text-gray-400 line-through' : 'text-gray-800'}`}>
                                {item.food}
                              </h3>
                            </div>
                            <div className="flex items-center gap-4 text-sm text-gray-600 ml-8">
                              <span>칼로리: {item.calories}kcal</span>
                              <span>날짜: {item.date}</span>
                            </div>
                          </div>
                        )}
                      </div>

                      {/* 액션 버튼 */}
                      <div className="flex gap-2">
                        <button
                          onClick={() => deleteItem(item.id)}
                          className="text-red-500 hover:text-red-700 p-2 hover:bg-red-50 rounded-lg transition-colors"
                        >
                          <Trash2 size={16} />
                        </button>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}