# 📘 Fit4U - 개인 맞춤형 건강관리 서비스

> AI 기반 식단 · 운동 루틴 생성, 리포트 분석, 챗봇 코칭, 관리자 기능까지 포함한 헬스케어 통합 플랫폼

---

## 🔧 프로젝트 개요

**Fit4U**는 사용자 맞춤형 건강 관리를 목표로 하는 플랫폼입니다. 사용자는 자신의 **신체 정보**를 입력하고, **식사·운동 기록**을 통해 AI가 자동으로 추천 루틴과 리포트를 제공합니다. 트레이너 챗봇, 게시판 기능, 관리자 페이지까지 포함된 올인원 시스템입니다.

---

## 🧩 주요 기능

| 기능 구분 | 설명 |
|----------|------|
| 🥗 식단 분석 | 사진 기반 영양소 자동 분석, 칼로리 최적화 추천 |
| 🏋 운동 루틴 추천 | METs 기반 맞춤 루틴 제공, 캘린더 기록 |
| 🧠 주간 리포트 | 식단·운동 비교 분석 + 피드백 리포트 생성 |
| 💬 챗봇 | LLM 기반 트레이너 챗봇 (LangChain + FastAPI) |
| 📋 1:1 문의, 공지사항 | 사용자 문의 등록, 관리자 답변 시스템 |
| 📦 관리자 기능 | 전체 회원/게시글 관리, 답변 등록, LLM 이미지 생성 후 MMS 전송 |

---

## 🏗️ 프로젝트 구성

```
📁 team6_react       # React 기반 프론트엔드
  ├─ public/
  ├─ src/
  │   ├─ member/, inquiry/, notice/, staff/, backofice/, findGym/
  └─ team6_build/   # React 빌드 결과

📁 team6_v2sbm3c     # Spring Boot 백엔드
  ├─ src/main/java/
  ├─ build.gradle
  └─ 설정 파일 다수 (.settings, .idea 등)

📁 fastAPI           # FastAPI 기반 AI 분석 서버
  ├─ weekly_report.py, PSO_SA_Optimizer.py, apitool.py, main.py
  ├─ foodAI/, contentAI/, ChatAI/
  └─ LLM 연동 및 AI 알고리즘 포함
```

---

## ⚙️ 기술 스택

| 구분 | 기술 |
|------|------|
| **Frontend** | React, JavaScript, CSS, HTML5 |
| **Backend** | Spring Boot, Java, MyBatis, Oracle DB |
| **AI Server** | FastAPI, Python, LangChain, OpenAI API |
| **배포 및 기타** | GitHub Actions, Ubuntu, Gabia GCloud |

---

## 👥 팀원 소개

| 이름 | 역할 | 개발 요소 |
|---------|------|-----------|
| **강탄우** | Team Leader / LLM | LangChain 기반 식단 자동 생성 시스템 설계 및 구현 (Nutritionix, PSO-SA 최적화),<br>식사 기록 / 운동 루틴 관리용 캘린더 기능 기획 및 백엔드 개발,<br>주간 리포트 자동 생성 및 시각화 기능 구현 |
| **김두교** | Data Architecture | 회원, 로그인, 로그아웃, 아이디 / 비밀번호 찾기(생성), 비밀번호 변경, 음식 이미지 분석<br>LangChain 기반 코칭형 채팅, LLAMA INDEX 기반 FAQ 채팅, 관리자 로그인, 아이디 / 비밀번호 찾기<br>회원 / 접속 IP / IP 접속 이력 / 회원 인증 / 회원 로그인 로그 관리<br>LLM 기반 서비스 홍보 MMS/EMAIL 전송, 단일 IP 다중 접속 차단 |
| **유은재** | Backend | 회원 기본정보, 식단과 루틴 생성에 필요한 회원 신체정보와 마이페이지,<br>React 기반의 공지사항 게시판, React 서버와 Spring Boot 서버 통신 |
| **조현중** | Frontend | LangChain 기반 감정 분석 및 요약 게시판 기능 구현,<br>사용자 정보 기반 운동 루틴 자동 생성 시스템 설계 및 FastAPI 백엔드 개발,<br>Spring Boot 기반 메인 페이지 및 마이페이지 템플릿 구성 |


---

## 🏁 마무리

Fit4U는 단순 기록이 아닌 **분석 기반의 건강관리**를 목표로 합니다. 머신러닝 기반 최적화, LLM 챗봇, 맞춤형 루틴 제공을 통해 **진짜 도움이 되는 헬스케어 플랫폼**을 만들고자 했습니다.


---

## 🌐 배포 및 시연

- 🔗 **배포 주소**: [http://121.78.128.122:9093/](http://121.78.128.122:9093/)  
- 🎥 **시연 영상**: [영상 보기](https://drive.google.com/file/d/102Q_kUehIBb5xrWzeTXp3r57CNpSHlDP/view?usp=drive_link)