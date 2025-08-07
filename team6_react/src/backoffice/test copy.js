import { useEffect, useState } from 'react';
import {
  Plus, MessageCircle, Dumbbell, UtensilsCrossed,
  Trash2, Save, X, CheckCircle, Circle
} from 'lucide-react';

const tabConfig = [
  { key: 'posts', label: '게시글', icon: MessageCircle },
  { key: 'comments', label: '댓글', icon: MessageCircle },
  { key: 'workouts', label: '운동루틴', icon: Dumbbell },
  { key: 'diet', label: '식단루틴', icon: UtensilsCrossed }
];

export default function Backoffice() {
  const [activeTab, setActiveTab] = useState('posts');
  const [sortOrder, setSortOrder] = useState('latest');
  const [searchQuery, setSearchQuery] = useState('');

  const [posts, setPosts] = useState([]);
  const [comments, setComments] = useState([]);
  const [workoutRoutines, setWorkoutRoutines] = useState([]);
  const [dietRoutines, setDietRoutines] = useState([]);

  useEffect(() => {
    const fetchData = async () => {
      const baseUrl = "http://localhost:9093";
      try {
        if (activeTab === 'posts') {
          const res = await fetch(`${baseUrl}/backoffice/list_all`);
          const data = await res.json();
          setPosts(data);
        } else if (activeTab === 'comments') {
          const res = await fetch(`${baseUrl}/backoffice/list_all`);
          const data = await res.json();
          setComments(data);
        } else if (activeTab === 'workouts') {
          const res = await fetch(`${baseUrl}/backoffice/list_all`);
          const data = await res.json();
          setWorkoutRoutines(data);
        } else if (activeTab === 'diet') {
          const res = await fetch(`${baseUrl}/backoffice/list_all`);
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
      case 'workouts': list = workoutRoutines; break;
      case 'diet': list = dietRoutines; break;
      default: list = [];
    }

    if (searchQuery.trim()) {
      list = list.filter(item => (item.author || '').includes(searchQuery));
    }

    if (activeTab === 'posts' || activeTab === 'comments') {
      if (sortOrder === 'title') {
        list = [...list].sort((a, b) => (a.title || a.content).localeCompare(b.title || b.content));
      } else {
        list = [...list].sort((a, b) => new Date(b.date) - new Date(a.date));
      }
    }

    return list;
  };

  const deleteItem = (id) => {
    switch (activeTab) {
      case 'posts': setPosts(posts.filter(item => item.id !== id)); break;
      case 'comments': setComments(comments.filter(item => item.id !== id)); break;
      case 'workouts': setWorkoutRoutines(workoutRoutines.filter(item => item.id !== id)); break;
      case 'diet': setDietRoutines(dietRoutines.filter(item => item.id !== id)); break;
    }
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-50 to-blue-50">
      <div className="container mx-auto px-4 py-8">
        <h1 className="text-4xl font-bold text-center mb-8 text-gray-800">백오피스 관리 시스템</h1>

        <div className="flex justify-center mb-8">
          <div className="bg-white rounded-xl shadow-lg p-2 flex gap-1">
            {tabConfig.map(({ key, label, icon: Icon }) => (
              <button
                key={key}
                onClick={() => setActiveTab(key)}
                className={`px-4 py-3 rounded-lg font-medium flex items-center gap-2 transition-all duration-200 ${
                  activeTab === key ? 'bg-blue-500 text-white' : 'text-gray-600 hover:text-blue-500 hover:bg-blue-50'
                }`}
              >
                <Icon size={18} /> {label}
              </button>
            ))}
          </div>
        </div>

        <div className="max-w-6xl mx-auto">
          <div className="flex justify-between items-center mb-4">
            <input
              type="text"
              placeholder="작성자 검색"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              className="w-1/2 p-2 border rounded-lg text-sm"
            />
            {(activeTab === 'posts' || activeTab === 'comments') && (
              <div className="flex gap-2">
                <button onClick={() => setSortOrder('latest')} className={`px-3 py-2 rounded-lg text-sm border ${sortOrder === 'latest' ? 'bg-blue-500 text-white' : 'text-gray-600'}`}>
                  생성일순
                </button>
                <button onClick={() => setSortOrder('title')} className={`px-3 py-2 rounded-lg text-sm border ${sortOrder === 'title' ? 'bg-blue-500 text-white' : 'text-gray-600'}`}>
                  제목순
                </button>
              </div>
            )}
          </div>

          <div className="bg-white rounded-xl shadow-lg overflow-hidden">
            {getCurrentList().length === 0 ? (
              <div className="p-8 text-center text-gray-500">
                항목이 없습니다.
              </div>
            ) : (
              <div className="divide-y divide-gray-100">
                {getCurrentList().map((item, index) => (
                  <div key={item.id || index} className="p-4 hover:bg-gray-50">
                    <div className="flex justify-between">
                      <div>
                        {activeTab === 'posts' && (
                          <>
                            <h3 className="font-semibold">{item.title}</h3>
                            <p className="text-sm text-gray-600">{item.content}</p>
                            <p className="text-xs text-gray-400">{item.author} | {item.date}</p>
                          </>
                        )}
                        {activeTab === 'comments' && (
                          <>
                            <p className="text-gray-800">{item.content}</p>
                            <p className="text-xs text-gray-400">{item.author} | {item.date}</p>
                          </>
                        )}
                        {activeTab === 'workouts' && (
                          <>
                            <p className="font-semibold">{item.name} - {item.duration}</p>
                            <p className="text-xs text-gray-500">{item.intensity} | {item.date}</p>
                          </>
                        )}
                        {activeTab === 'diet' && (
                          <>
                            <p className="font-semibold">{item.meal}: {item.food}</p>
                            <p className="text-xs text-gray-500">{item.calories}kcal | {item.date}</p>
                          </>
                        )}
                      </div>
                      <div>
                        <button onClick={() => deleteItem(item.id)} className="text-red-500 hover:text-red-700">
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
