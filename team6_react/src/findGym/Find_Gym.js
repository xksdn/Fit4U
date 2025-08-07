import React, { useEffect, useRef, useState } from "react";

const FindGym = () => {
  const mapRef = useRef(null);
  const apikey = process.env.REACT_APP_KAKAO_MAP_API_KEY;
  
  const [distance, setDistance] = useState(2); // 기본 거리 2km
  const [searchRadius, setSearchRadius] = useState(2000); // m 단위
  const [isSearching, setIsSearching] = useState(false);
  const [selectedGym, setSelectedGym] = useState(null);
  const [isLocationLoading, setIsLocationLoading] = useState(true);
  const [locationError, setLocationError] = useState(null);

  const [userLocation, setUserLocation] = useState({
    lat: 37.5665,
    lng: 126.9780,
  });

  const [gymList, setGymList] = useState([]);
  const [allGymsData, setAllGymsData] = useState([]); // 전체 검색 결과 저장
  const mapInstance = useRef(null);
  const markersRef = useRef([]);
  const userMarkerRef = useRef(null);

  // 거리 계산 함수 (Haversine 공식)
  const calculateDistance = (lat1, lng1, lat2, lng2) => {
    const R = 6371;
    const dLat = ((lat2 - lat1) * Math.PI) / 180;
    const dLng = ((lng2 - lng1) * Math.PI) / 180;

    const a =
      Math.sin(dLat / 2) ** 2 +
      Math.cos((lat1 * Math.PI) / 180) *
        Math.cos((lat2 * Math.PI) / 180) *
        Math.sin(dLng / 2) ** 2;

    const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    return R * c;
  };

  // 현재 위치 획득
  useEffect(() => {
    if (!apikey) {
      console.error("Kakao API key is missing!");
      return;
    }

    getCurrentLocation();
  }, [apikey]);

  // 현재 위치 획득 함수
  const getCurrentLocation = () => {
    setIsLocationLoading(true);
    setLocationError(null);

    if (!navigator.geolocation) {
      setLocationError("이 브라우저는 위치 서비스를 지원하지 않습니다.");
      setIsLocationLoading(false);
      return;
    }

    const options = {
      enableHighAccuracy: true, // 높은 정확도
      timeout: 10000, // 10초 타임아웃
      maximumAge: 300000 // 5분간 캐시된 위치 사용
    };

    navigator.geolocation.getCurrentPosition(
      (position) => {
        const newLocation = {
          lat: position.coords.latitude,
          lng: position.coords.longitude,
        };
        
        setUserLocation(newLocation);
        setIsLocationLoading(false);
        
        console.log("위치 획득 성공:", newLocation);
        console.log("정확도:", position.coords.accuracy, "미터");
      },
      (error) => {
        console.error("위치 획득 실패:", error);
        let errorMessage = "위치를 가져올 수 없습니다.";
        
        switch (error.code) {
          case error.PERMISSION_DENIED:
            errorMessage = "위치 접근 권한이 거부되었습니다. 브라우저 설정에서 위치 권한을 허용해주세요.";
            break;
          case error.POSITION_UNAVAILABLE:
            errorMessage = "위치 정보를 사용할 수 없습니다.";
            break;
          case error.TIMEOUT:
            errorMessage = "위치 요청이 시간 초과되었습니다.";
            break;
        }
        
        setLocationError(errorMessage);
        setIsLocationLoading(false);
        
        // 기본 위치 (서울 시청) 사용
        alert(`${errorMessage}\n기본 위치(서울 시청)를 사용합니다.`);
      },
      options
    );
  };

  // 지도 초기화 - 페이지 로드 시 즉시 지도 표시
  useEffect(() => {
    // 이미 스크립트가 로드되었는지 확인
    if (window.kakao && window.kakao.maps) {
      initializeMap();
      return;
    }

    const script = document.createElement("script");
    script.src = `//dapi.kakao.com/v2/maps/sdk.js?appkey=${apikey}&libraries=services&autoload=false`;
    script.async = true;

    script.onload = () => {
      window.kakao.maps.load(() => {
        initializeMap();
      });
    };

    document.head.appendChild(script);

    function initializeMap() {
      const { kakao } = window;
      const container = mapRef.current;
      const center = new kakao.maps.LatLng(userLocation.lat, userLocation.lng);

      const options = {
        center,
        level: 5, // 처음에는 좀 더 넓은 영역 표시
      };

      const map = new kakao.maps.Map(container, options);
      mapInstance.current = map;

      // 내 위치 마커 (파란색 별)
      const userMarker = new kakao.maps.Marker({
        position: center,
        map,
        title: "내 위치",
        image: new kakao.maps.MarkerImage(
          'https://t1.daumcdn.net/localimg/localimages/07/mapapidoc/markerStar.png',
          new kakao.maps.Size(24, 35)
        )
      });
      userMarkerRef.current = userMarker;

      // 내 위치 인포윈도우
      const userInfowindow = new kakao.maps.InfoWindow({
        content: '<div style="padding:5px;font-size:12px;">📍 내 위치</div>'
      });
      
      // 처음 로드 시 내 위치 표시
      userInfowindow.open(map, userMarker);
      
      // 3초 후 인포윈도우 닫기
      setTimeout(() => {
        userInfowindow.close();
      }, 3000);
    }
  }, [apikey, userLocation]);

  // 헬스장 검색 함수
  const searchGyms = () => {
    if (!mapInstance.current || !window.kakao) {
      console.error("지도가 아직 초기화되지 않았습니다");
      return;
    }
    
    setIsSearching(true);
    const { kakao } = window;
    const center = new kakao.maps.LatLng(userLocation.lat, userLocation.lng);
    const ps = new kakao.maps.services.Places();

    const callback = (result, status) => {
      setIsSearching(false);
      
      if (status === kakao.maps.services.Status.OK) {
        const gymsWithDistance = result
          .map((place) => {
            const distanceKm = calculateDistance(
              userLocation.lat,
              userLocation.lng,
              parseFloat(place.y),
              parseFloat(place.x)
            );
            return { ...place, distance: distanceKm };
          })
          .sort((a, b) => a.distance - b.distance);

        // 전체 검색 결과 저장 (필터링 전)
        setAllGymsData(gymsWithDistance);

        // 현재 거리 설정에 맞는 헬스장만 필터링
        const sortedGyms = gymsWithDistance.filter(gym => gym.distance <= distance);
        setGymList(sortedGyms);

        // 기존 마커 제거
        markersRef.current.forEach((m) => m.setMap(null));
        markersRef.current = [];

        // 전체 검색 결과에 마커 생성 (보이지 않게)
        gymsWithDistance.forEach((place, index) => {
          const pos = new kakao.maps.LatLng(place.y, place.x);
          const marker = new kakao.maps.Marker({
            position: pos,
            map: null, // 처음에는 지도에 표시하지 않음
          });

          const content = `
            <div style="padding:10px;font-size:13px;min-width:250px;">
              <strong style="font-size:15px;">${place.place_name}</strong><br/>
              <span style="color:#666;">주소:</span> ${place.road_address_name || place.address_name}<br/>
              <span style="color:#666;">전화:</span> ${place.phone || "정보 없음"}<br/>
              <span style="color:#666;">거리:</span> ${place.distance.toFixed(2)}km<br/>
              <a href="${place.place_url}" target="_blank" style="color:#4A90E2;text-decoration:none;">상세 보기 →</a>
            </div>
          `;
          const infowindow = new kakao.maps.InfoWindow({ content });

          kakao.maps.event.addListener(marker, "click", () => {
            infowindow.open(mapInstance.current, marker);
            setSelectedGym(place.id);
          });

          place._marker = marker;
          place._infowindow = infowindow;
        });

        // 현재 거리 범위 내의 마커만 지도에 표시
        sortedGyms.forEach((place) => {
          if (place._marker) {
            place._marker.setMap(mapInstance.current);
            markersRef.current.push(place._marker);
          }
        });

        // 검색 범위 원 그리기
        const circle = new kakao.maps.Circle({
          center: center,
          radius: searchRadius,
          strokeWeight: 2,
          strokeColor: '#4A90E2',
          strokeOpacity: 0.8,
          strokeStyle: 'dashed',
          fillColor: '#4A90E2',
          fillOpacity: 0.1
        });
        circle.setMap(mapInstance.current);
        
        // 3초 후 원 제거
        setTimeout(() => {
          circle.setMap(null);
        }, 3000);

        // 검색 결과에 맞게 지도 영역 조절
        if (sortedGyms.length > 0) {
          const bounds = new kakao.maps.LatLngBounds();
          bounds.extend(center); // 내 위치 포함
          
          sortedGyms.forEach(gym => {
            bounds.extend(new kakao.maps.LatLng(gym.y, gym.x));
          });
          
          mapInstance.current.setBounds(bounds);
        }
      } else {
        setGymList([]);
        setAllGymsData([]);
        alert("검색 결과가 없습니다. 검색 반경을 늘려보세요.");
      }
    };

    ps.keywordSearch("헬스장", callback, {
      location: center,
      radius: searchRadius,
    });
  };

  // 거리 변경 핸들러
  const handleDistanceChange = (e) => {
    const newDistance = parseInt(e.target.value);
    setDistance(newDistance);
    setSearchRadius(newDistance * 1000);
    
    // 이미 검색한 결과가 있다면 실시간으로 필터링
    if (allGymsData.length > 0) {
      const filteredGyms = allGymsData
        .filter(gym => gym.distance <= newDistance)
        .sort((a, b) => a.distance - b.distance);

      // 지도에서 모든 마커 제거
      markersRef.current.forEach((m) => m.setMap(null));
      markersRef.current = [];

      // 새로운 범위에 맞는 마커만 지도에 표시
      filteredGyms.forEach((place) => {
        if (place._marker) {
          place._marker.setMap(mapInstance.current);
          markersRef.current.push(place._marker);
        }
      });

      setGymList(filteredGyms);
      setSelectedGym(null);

      // 새로운 검색 범위 원 표시
      if (mapInstance.current && window.kakao) {
        const { kakao } = window;
        const center = new kakao.maps.LatLng(userLocation.lat, userLocation.lng);
        
        const circle = new kakao.maps.Circle({
          center: center,
          radius: newDistance * 1000,
          strokeWeight: 2,
          strokeColor: '#4A90E2',
          strokeOpacity: 0.8,
          strokeStyle: 'dashed',
          fillColor: '#4A90E2',
          fillOpacity: 0.1
        });
        circle.setMap(mapInstance.current);
        
        // 2초 후 원 제거
        setTimeout(() => {
          circle.setMap(null);
        }, 2000);

        // 지도 영역을 새로운 결과에 맞게 조절
        if (filteredGyms.length > 0) {
          const bounds = new kakao.maps.LatLngBounds();
          bounds.extend(center); // 내 위치 포함
          
          filteredGyms.forEach(gym => {
            bounds.extend(new kakao.maps.LatLng(gym.y, gym.x));
          });
          
          mapInstance.current.setBounds(bounds);
        }
      }
    }
  };

  // 검색 버튼 클릭
  const handleSearch = () => {
    searchGyms();
  };

  // 리스트 클릭 시 지도 이동
  const handleGymClick = (gym) => {
    const map = mapInstance.current;
    const marker = gym._marker;
    const infowindow = gym._infowindow;

    if (map && marker && infowindow) {
      map.panTo(marker.getPosition());
      map.setLevel(2);
      infowindow.open(map, marker);
      setSelectedGym(gym.id);
    }
  };

  // 내 위치로 돌아가기
  const handleReturnToMyLocation = () => {
    const map = mapInstance.current;
    const { kakao } = window;
    
    if (map && kakao) {
      const center = new kakao.maps.LatLng(userLocation.lat, userLocation.lng);
      map.panTo(center);
      map.setLevel(5);
      
      // 내 위치 인포윈도우 다시 표시
      if (userMarkerRef.current) {
        const userInfowindow = new kakao.maps.InfoWindow({
          content: '<div style="padding:5px;font-size:12px;">📍 내 위치</div>'
        });
        userInfowindow.open(map, userMarkerRef.current);
        
        // 2초 후 인포윈도우 닫기
        setTimeout(() => {
          userInfowindow.close();
        }, 2000);
      }
    }
  };

  // 위치 새로고침
  const handleRefreshLocation = () => {
    getCurrentLocation();
  };

  // 스타일 정의
  const containerStyle = {
    display: 'flex',
    flexDirection: 'column',
    height: '80vh',
    maxHeight: '800px',
    backgroundColor: '#f9fafb',
    margin: '20px auto',
    maxWidth: '1400px',
    borderRadius: '12px',
    overflow: 'hidden',
    boxShadow: '0 10px 25px rgba(0, 0, 0, 0.1)'
  };

  const headerStyle = {
    backgroundColor: 'white',
    boxShadow: '0 4px 6px rgba(0, 0, 0, 0.05)',
    padding: '20px 24px'
  };

  const titleStyle = {
    fontSize: '20px',
    fontWeight: 'bold',
    color: '#1f2937',
    marginBottom: '12px'
  };

  const formContainerStyle = {
    display: 'flex',
    flexWrap: 'wrap',
    alignItems: 'center',
    gap: '16px'
  };

  const formGroupStyle = {
    flex: '1 1 200px',
    minWidth: '200px'
  };

  const labelStyle = {
    display: 'block',
    fontSize: '14px',
    fontWeight: '500',
    color: '#374151',
    marginBottom: '8px'
  };

  const sliderContainerStyle = {
    display: 'flex',
    alignItems: 'center',
    gap: '12px'
  };

  const sliderLabelStyle = {
    fontSize: '14px',
    color: '#6b7280'
  };

  const sliderStyle = {
    flex: '1',
    height: '8px',
    backgroundColor: '#e5e7eb',
    borderRadius: '8px',
    appearance: 'none',
    cursor: 'pointer',
    accentColor: '#2563eb'
  };

  const buttonStyle = {
    padding: '8px 24px',
    borderRadius: '8px',
    fontWeight: '500',
    transition: 'all 0.2s',
    transform: 'scale(1)',
    backgroundColor: isSearching ? '#9ca3af' : '#2563eb',
    color: 'white',
    boxShadow: isSearching ? 'none' : '0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06)',
    cursor: isSearching ? 'not-allowed' : 'pointer',
    border: 'none'
  };

  const buttonHoverStyle = {
    backgroundColor: '#1d4ed8',
    boxShadow: '0 10px 15px -3px rgba(0, 0, 0, 0.1), 0 4px 6px -2px rgba(0, 0, 0, 0.05)',
    transform: 'scale(1.05)'
  };

  const countInfoStyle = {
    marginTop: '12px',
    fontSize: '14px',
    color: '#4b5563'
  };

  const mainContentStyle = {
    flex: '1',
    display: 'flex',
    overflow: 'hidden'
  };

  const mapContainerStyle = {
    flex: '1',
    position: 'relative'
  };

  const mapStyle = {
    width: '100%',
    height: '100%'
  };

  const locationInfoStyle = {
    position: 'absolute',
    top: '16px',
    left: '16px',
    backgroundColor: 'white',
    borderRadius: '8px',
    boxShadow: '0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06)',
    padding: '8px 12px',
    fontSize: '14px'
  };

  const myLocationButtonStyle = {
    position: 'absolute',
    bottom: '20px',
    right: '20px',
    backgroundColor: '#2563eb',
    color: 'white',
    border: 'none',
    borderRadius: '50%',
    width: '50px',
    height: '50px',
    cursor: 'pointer',
    boxShadow: '0 4px 12px rgba(37, 99, 235, 0.4)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    fontSize: '18px',
    transition: 'all 0.2s',
    zIndex: 1000
  };

  const myLocationButtonHoverStyle = {
    backgroundColor: '#1d4ed8',
    transform: 'scale(1.1)',
    boxShadow: '0 6px 16px rgba(37, 99, 235, 0.6)'
  };

  const refreshLocationButtonStyle = {
    position: 'absolute',
    bottom: '80px',
    right: '20px',
    backgroundColor: '#059669',
    color: 'white',
    border: 'none',
    borderRadius: '50%',
    width: '45px',
    height: '45px',
    cursor: 'pointer',
    boxShadow: '0 4px 12px rgba(5, 150, 105, 0.4)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    fontSize: '16px',
    transition: 'all 0.2s',
    zIndex: 1000
  };

  const refreshLocationButtonHoverStyle = {
    backgroundColor: '#047857',
    transform: 'scale(1.1)',
    boxShadow: '0 6px 16px rgba(5, 150, 105, 0.6)'
  };

  const sidebarStyle = {
    width: '320px',
    backgroundColor: 'white',
    boxShadow: '0 25px 50px -12px rgba(0, 0, 0, 0.25)',
    overflowY: 'auto',
    maxHeight: '100%'
  };

  const sidebarHeaderStyle = {
    position: 'sticky',
    top: '0',
    background: 'linear-gradient(to right, #2563eb, #1d4ed8)',
    color: 'white',
    padding: '16px'
  };

  const sidebarTitleStyle = {
    fontSize: '18px',
    fontWeight: 'bold'
  };

  const emptyStateStyle = {
    padding: '32px',
    textAlign: 'center',
    color: '#6b7280'
  };

  const emptyIconStyle = {
    fontSize: '60px',
    marginBottom: '16px'
  };

  const emptyTextStyle = {
    fontWeight: '500',
    marginBottom: '4px'
  };

  const emptyHintStyle = {
    marginTop: '16px',
    fontSize: '12px',
    color: '#9ca3af'
  };

  const listStyle = {
    borderTop: '1px solid #e5e7eb'
  };

  const listItemStyle = (isSelected) => ({
    padding: '16px',
    borderBottom: '1px solid #e5e7eb',
    cursor: 'pointer',
    transition: 'background-color 0.2s',
    backgroundColor: isSelected ? '#eff6ff' : 'white',
    borderLeft: isSelected ? '4px solid #2563eb' : 'none'
  });

  const itemHeaderStyle = {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'flex-start',
    marginBottom: '8px'
  };

  const itemBadgeStyle = {
    display: 'inline-block',
    backgroundColor: '#dbeafe',
    color: '#1e40af',
    fontSize: '12px',
    padding: '2px 8px',
    borderRadius: '4px'
  };

  const itemDistanceStyle = {
    fontSize: '14px',
    fontWeight: 'bold',
    color: '#2563eb'
  };

  const itemNameStyle = {
    fontWeight: 'bold',
    color: '#1f2937',
    marginBottom: '4px'
  };

  const itemAddressStyle = {
    fontSize: '14px',
    color: '#4b5563',
    marginBottom: '4px'
  };

  const itemPhoneStyle = {
    fontSize: '14px',
    color: '#4b5563'
  };

  const itemLinkStyle = {
    marginTop: '8px',
    display: 'flex',
    gap: '8px'
  };

  const linkStyle = {
    fontSize: '12px',
    color: '#2563eb',
    textDecoration: 'none'
  };

  const linkHoverStyle = {
    color: '#1e40af',
    textDecoration: 'underline'
  };

  const spinnerStyle = {
    display: 'inline-flex',
    alignItems: 'center',
    gap: '8px'
  };

  const spinIconStyle = {
    animation: 'spin 1s linear infinite'
  };

  return (
    <div style={containerStyle}>
      {/* 헤더 및 검색 폼 */}
      <div style={headerStyle}>
        <h2 style={titleStyle}>
          🏋️ 내 주변 헬스장 찾기
        </h2>
        
        <div style={formContainerStyle}>
          <div style={formGroupStyle}>
            <label style={labelStyle}>
              검색 반경: <span style={{color: '#2563eb', fontWeight: 'bold'}}>{distance}km</span>
            </label>
            <div style={sliderContainerStyle}>
              <span style={sliderLabelStyle}>1km</span>
              <input
                type="range"
                min="1"
                max="10"
                value={distance}
                onChange={handleDistanceChange}
                style={sliderStyle}
              />
              <span style={sliderLabelStyle}>10km</span>
            </div>
          </div>
          
          <button
            onClick={handleSearch}
            disabled={isSearching}
            style={buttonStyle}
            onMouseEnter={(e) => {
              if (!isSearching) {
                Object.assign(e.target.style, buttonHoverStyle);
              }
            }}
            onMouseLeave={(e) => {
              if (!isSearching) {
                Object.assign(e.target.style, buttonStyle);
              }
            }}
          >
            {isSearching ? (
              <span style={spinnerStyle}>
                <span style={spinIconStyle}>⏳</span> 검색 중...
              </span>
            ) : (
              '🔍 헬스장 검색'
            )}
          </button>
        </div>
        
        {gymList.length > 0 && (
          <div style={countInfoStyle}>
            총 <span style={{fontWeight: 'bold', color: '#2563eb'}}>{gymList.length}개</span>의 헬스장을 찾았습니다
          </div>
        )}
      </div>

      {/* 지도와 리스트 컨테이너 */}
      <div style={mainContentStyle}>
        {/* 지도 영역 */}
        <div style={mapContainerStyle}>
          <div
            ref={mapRef}
            style={mapStyle}
          ></div>
          
          {/* 현재 위치 표시 */}
          <div style={locationInfoStyle}>
            {isLocationLoading ? (
              <span>📍 위치 확인 중...</span>
            ) : locationError ? (
              <span style={{color: '#dc2626'}}>📍 위치 오류: 기본 위치 사용</span>
            ) : (
              <span>📍 현재 위치: {userLocation.lat.toFixed(4)}, {userLocation.lng.toFixed(4)}</span>
            )}
          </div>
          
          {/* 위치 새로고침 버튼 */}
          <button
            onClick={handleRefreshLocation}
            disabled={isLocationLoading}
            style={{
              ...refreshLocationButtonStyle,
              opacity: isLocationLoading ? 0.6 : 1,
              cursor: isLocationLoading ? 'not-allowed' : 'pointer'
            }}
            onMouseEnter={(e) => {
              if (!isLocationLoading) {
                Object.assign(e.target.style, refreshLocationButtonHoverStyle);
              }
            }}
            onMouseLeave={(e) => {
              if (!isLocationLoading) {
                Object.assign(e.target.style, refreshLocationButtonStyle);
              }
            }}
            title="위치 새로고침"
          >
            {isLocationLoading ? '⏳' : '🔄'}
          </button>
          
          {/* 내 위치로 돌아가기 버튼 */}
          <button
            onClick={handleReturnToMyLocation}
            style={myLocationButtonStyle}
            onMouseEnter={(e) => {
              Object.assign(e.target.style, myLocationButtonHoverStyle);
            }}
            onMouseLeave={(e) => {
              Object.assign(e.target.style, myLocationButtonStyle);
            }}
            title="내 위치로 돌아가기"
          >
            🎯
          </button>
        </div>

        {/* 헬스장 리스트 */}
        <div style={sidebarStyle}>
          <div style={sidebarHeaderStyle}>
            <h3 style={sidebarTitleStyle}>📋 헬스장 목록</h3>
          </div>
          
          {gymList.length === 0 ? (
            <div style={emptyStateStyle}>
              <div style={emptyIconStyle}>🏋️</div>
              <p style={emptyTextStyle}>검색 버튼을 눌러</p>
              <p style={emptyTextStyle}>주변 헬스장을 찾아보세요</p>
              <div style={emptyHintStyle}>
                <p>💡 슬라이더로 검색 범위를 조절한 후</p>
                <p>검색 버튼을 클릭하세요</p>
              </div>
            </div>
          ) : (
            <ul style={listStyle}>
              {gymList.map((gym, index) => (
                <li
                  key={gym.id}
                  onClick={() => handleGymClick(gym)}
                  style={listItemStyle(selectedGym === gym.id)}
                  onMouseEnter={(e) => {
                    if (selectedGym !== gym.id) {
                      e.target.style.backgroundColor = '#eff6ff';
                    }
                  }}
                  onMouseLeave={(e) => {
                    if (selectedGym !== gym.id) {
                      e.target.style.backgroundColor = 'white';
                    }
                  }}
                >
                  <div style={itemHeaderStyle}>
                    <span style={itemBadgeStyle}>
                      #{index + 1}
                    </span>
                    <span style={itemDistanceStyle}>
                      {gym.distance.toFixed(2)} km
                    </span>
                  </div>
                  
                  <h4 style={itemNameStyle}>
                    {gym.place_name}
                  </h4>
                  
                  <p style={itemAddressStyle}>
                    📍 {gym.road_address_name || gym.address_name}
                  </p>
                  
                  {gym.phone && (
                    <p style={itemPhoneStyle}>
                      📞 {gym.phone}
                    </p>
                  )}
                  
                  <div style={itemLinkStyle}>
                    <a
                      href={gym.place_url}
                      target="_blank"
                      rel="noopener noreferrer"
                      onClick={(e) => e.stopPropagation()}
                      style={linkStyle}
                      onMouseEnter={(e) => {
                        Object.assign(e.target.style, linkHoverStyle);
                      }}
                      onMouseLeave={(e) => {
                        Object.assign(e.target.style, linkStyle);
                      }}
                    >
                      상세정보 →
                    </a>
                  </div>
                </li>
              ))}
            </ul>
          )}
        </div>
      </div>

      <style jsx>{`
        @keyframes spin {
          from {
            transform: rotate(0deg);
          }
          to {
            transform: rotate(360deg);
          }
        }
      `}</style>
    </div>
  );
};

export default FindGym;