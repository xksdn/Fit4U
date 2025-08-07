-- 전제: 시퀀스 생성되어 있음
-- CREATE SEQUENCE join_ip_seq START WITH 1 INCREMENT BY 1 NOCACHE;

INSERT INTO JOIN_IP (
    ip_id, ip_address, ip_country_name, ip_country_code,
    ip_region_name, ip_region_code, ip_city_name,
    ip_isp, ip_rdate, ip_mdate, ip_is_block, ip_is_mobile
) VALUES (join_ip_seq.NEXTVAL, '192.168.0.1', 'South Korea', 'KR', 'Seoul', '11', 'Seoul', 'KT', SYSDATE, SYSDATE, 'N', 'N');

INSERT INTO JOIN_IP VALUES (join_ip_seq.NEXTVAL, '203.0.113.10', 'Japan', 'JP', 'Tokyo', '13', 'Tokyo', 'NTT', SYSDATE, SYSDATE, 'Y', 'Y');
INSERT INTO JOIN_IP VALUES (join_ip_seq.NEXTVAL, '8.8.8.8', 'United States', 'US', 'California', 'CA', 'Mountain View', 'Google', SYSDATE, SYSDATE, 'N', 'N');
INSERT INTO JOIN_IP VALUES (join_ip_seq.NEXTVAL, '1.1.1.1', 'United States', 'US', 'California', 'CA', 'San Francisco', 'Cloudflare', SYSDATE, SYSDATE, 'N', 'Y');
INSERT INTO JOIN_IP VALUES (join_ip_seq.NEXTVAL, '168.126.63.1', 'South Korea', 'KR', 'Seoul', '11', 'Seoul', 'KT', SYSDATE, SYSDATE, 'N', 'Y');
INSERT INTO JOIN_IP VALUES (join_ip_seq.NEXTVAL, '114.114.114.114', 'China', 'CN', 'Beijing', '11', 'Beijing', 'China Telecom', SYSDATE, SYSDATE, 'Y', 'N');
INSERT INTO JOIN_IP VALUES (join_ip_seq.NEXTVAL, '208.67.222.222', 'United States', 'US', 'California', 'CA', 'San Francisco', 'OpenDNS', SYSDATE, SYSDATE, 'N', 'Y');
INSERT INTO JOIN_IP VALUES (join_ip_seq.NEXTVAL, '156.154.70.1', 'United States', 'US', 'Delaware', 'DE', 'Wilmington', 'Neustar', SYSDATE, SYSDATE, 'N', 'N');
INSERT INTO JOIN_IP VALUES (join_ip_seq.NEXTVAL, '210.220.163.82', 'South Korea', 'KR', 'Seoul', '11', 'Seoul', 'LG Uplus', SYSDATE, SYSDATE, 'Y', 'Y');
INSERT INTO JOIN_IP VALUES (join_ip_seq.NEXTVAL, '9.9.9.9', 'United States', 'US', 'California', 'CA', 'Berkeley', 'Quad9', SYSDATE, SYSDATE, 'N', 'N');

INSERT INTO JOIN_IP VALUES (join_ip_seq.NEXTVAL, '91.198.174.192', 'Netherlands', 'NL', 'Amsterdam', 'NH', 'Amsterdam', 'Wikimedia', SYSDATE, SYSDATE, 'N', 'N');
INSERT INTO JOIN_IP VALUES (join_ip_seq.NEXTVAL, '217.160.0.1', 'Germany', 'DE', 'Frankfurt', 'HE', 'Frankfurt', '1&1 IONOS', SYSDATE, SYSDATE, 'Y', 'N');
INSERT INTO JOIN_IP VALUES (join_ip_seq.NEXTVAL, '45.33.32.156', 'United States', 'US', 'Texas', 'TX', 'Dallas', 'Linode', SYSDATE, SYSDATE, 'Y', 'Y');
INSERT INTO JOIN_IP VALUES (join_ip_seq.NEXTVAL, '185.199.108.153', 'Netherlands', 'NL', 'Amsterdam', 'NH', 'Amsterdam', 'GitHub', SYSDATE, SYSDATE, 'N', 'N');
INSERT INTO JOIN_IP VALUES (join_ip_seq.NEXTVAL, '203.0.113.22', 'Japan', 'JP', 'Osaka', '27', 'Osaka', 'SoftBank', SYSDATE, SYSDATE, 'N', 'Y');
INSERT INTO JOIN_IP VALUES (join_ip_seq.NEXTVAL, '104.16.132.229', 'United States', 'US', 'California', 'CA', 'Los Angeles', 'Cloudflare', SYSDATE, SYSDATE, 'N', 'N');
INSERT INTO JOIN_IP VALUES (join_ip_seq.NEXTVAL, '23.235.33.141', 'United States', 'US', 'New York', 'NY', 'New York', 'Fastly', SYSDATE, SYSDATE, 'Y', 'N');
INSERT INTO JOIN_IP VALUES (join_ip_seq.NEXTVAL, '198.51.100.10', 'Australia', 'AU', 'Sydney', 'NSW', 'Sydney', 'Telstra', SYSDATE, SYSDATE, 'N', 'Y');
INSERT INTO JOIN_IP VALUES (join_ip_seq.NEXTVAL, '77.88.8.8', 'Russia', 'RU', 'Moscow', 'MSK', 'Moscow', 'Yandex', SYSDATE, SYSDATE, 'Y', 'N');
INSERT INTO JOIN_IP VALUES (join_ip_seq.NEXTVAL, '192.0.2.1', 'Brazil', 'BR', 'São Paulo', 'SP', 'São Paulo', 'Oi Telecom', SYSDATE, SYSDATE, 'N', 'Y');

INSERT INTO JOIN_IP VALUES (join_ip_seq.NEXTVAL, '203.0.113.55', 'Japan', 'JP', 'Tokyo', '13', 'Tokyo', 'KDDI', SYSDATE, SYSDATE, 'N', 'N');
INSERT INTO JOIN_IP VALUES (join_ip_seq.NEXTVAL, '202.108.22.5', 'China', 'CN', 'Beijing', '11', 'Beijing', 'ChinaNet', SYSDATE, SYSDATE, 'Y', 'Y');
INSERT INTO JOIN_IP VALUES (join_ip_seq.NEXTVAL, '151.101.1.69', 'United States', 'US', 'Washington', 'DC', 'Washington', 'Fastly', SYSDATE, SYSDATE, 'N', 'N');
INSERT INTO JOIN_IP VALUES (join_ip_seq.NEXTVAL, '203.113.5.1', 'Vietnam', 'VN', 'Hanoi', 'HN', 'Hanoi', 'VNPT', SYSDATE, SYSDATE, 'N', 'Y');
INSERT INTO JOIN_IP VALUES (join_ip_seq.NEXTVAL, '200.200.200.200', 'Brazil', 'BR', 'Rio de Janeiro', 'RJ', 'Rio', 'Oi Telecom', SYSDATE, SYSDATE, 'Y', 'N');
INSERT INTO JOIN_IP VALUES (join_ip_seq.NEXTVAL, '190.123.45.67', 'Argentina', 'AR', 'Buenos Aires', 'BA', 'Buenos Aires', 'Telecom Argentina', SYSDATE, SYSDATE, 'N', 'Y');
INSERT INTO JOIN_IP VALUES (join_ip_seq.NEXTVAL, '85.17.73.31', 'Netherlands', 'NL', 'Amsterdam', 'NH', 'Amsterdam', 'LeaseWeb', SYSDATE, SYSDATE, 'Y', 'N');
INSERT INTO JOIN_IP VALUES (join_ip_seq.NEXTVAL, '203.0.113.200', 'Singapore', 'SG', 'Central', '01', 'Singapore', 'StarHub', SYSDATE, SYSDATE, 'N', 'N');
INSERT INTO JOIN_IP VALUES (join_ip_seq.NEXTVAL, '52.95.110.1', 'Singapore', 'SG', 'Central', '01', 'Singapore', 'Amazon AWS', SYSDATE, SYSDATE, 'N', 'Y');
INSERT INTO JOIN_IP VALUES (join_ip_seq.NEXTVAL, '185.60.216.35', 'Ireland', 'IE', 'Dublin', 'D', 'Dublin', 'Meta', SYSDATE, SYSDATE, 'N', 'N');

commit;

BEGIN
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.1', 'South Korea', 'KR', 'Seoul', '11', 'Seoul', 'KT', SYSDATE, SYSDATE, 'N', 'Y');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.2', 'South Korea', 'KR', 'Busan', '26', 'Busan', 'SKB', SYSDATE, SYSDATE, 'N', 'N');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.3', 'South Korea', 'KR', 'Incheon', '28', 'Incheon', 'LGU+', SYSDATE, SYSDATE, 'N', 'Y');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.4', 'South Korea', 'KR', 'Daegu', '27', 'Daegu', 'KT', SYSDATE, SYSDATE, 'N', 'N');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.5', 'South Korea', 'KR', 'Daejeon', '30', 'Daejeon', 'SKB', SYSDATE, SYSDATE, 'Y', 'Y');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.6', 'South Korea', 'KR', 'Gwangju', '29', 'Gwangju', 'LGU+', SYSDATE, SYSDATE, 'N', 'N');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.7', 'South Korea', 'KR', 'Ulsan', '31', 'Ulsan', 'KT', SYSDATE, SYSDATE, 'N', 'Y');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.8', 'South Korea', 'KR', 'Sejong', '36', 'Sejong', 'SKB', SYSDATE, SYSDATE, 'N', 'N');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.9', 'South Korea', 'KR', 'Suwon', '41', 'Suwon', 'LGU+', SYSDATE, SYSDATE, 'N', 'Y');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.10', 'South Korea', 'KR', 'Changwon', '48', 'Changwon', 'KT', SYSDATE, SYSDATE, 'N', 'N');

  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.11', 'South Korea', 'KR', 'Goyang', '41', 'Goyang', 'SKB', SYSDATE, SYSDATE, 'Y', 'N');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.12', 'South Korea', 'KR', 'Yongin', '41', 'Yongin', 'LGU+', SYSDATE, SYSDATE, 'N', 'Y');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.13', 'South Korea', 'KR', 'Cheongju', '43', 'Cheongju', 'KT', SYSDATE, SYSDATE, 'N', 'N');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.14', 'South Korea', 'KR', 'Jeonju', '45', 'Jeonju', 'SKB', SYSDATE, SYSDATE, 'N', 'Y');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.15', 'South Korea', 'KR', 'Jeju', '50', 'Jeju', 'LGU+', SYSDATE, SYSDATE, 'N', 'N');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.16', 'South Korea', 'KR', 'Pohang', '47', 'Pohang', 'KT', SYSDATE, SYSDATE, 'N', 'Y');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.17', 'South Korea', 'KR', 'Mokpo', '46', 'Mokpo', 'SKB', SYSDATE, SYSDATE, 'Y', 'N');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.18', 'South Korea', 'KR', 'Gimhae', '48', 'Gimhae', 'LGU+', SYSDATE, SYSDATE, 'N', 'Y');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.19', 'South Korea', 'KR', 'Suncheon', '46', 'Suncheon', 'KT', SYSDATE, SYSDATE, 'N', 'N');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.20', 'South Korea', 'KR', 'Gunsan', '45', 'Gunsan', 'SKB', SYSDATE, SYSDATE, 'N', 'Y');

  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.21', 'South Korea', 'KR', 'Gangneung', '42', 'Gangneung', 'LGU+', SYSDATE, SYSDATE, 'N', 'N');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.22', 'South Korea', 'KR', 'Wonju', '42', 'Wonju', 'KT', SYSDATE, SYSDATE, 'N', 'Y');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.23', 'South Korea', 'KR', 'Andong', '47', 'Andong', 'SKB', SYSDATE, SYSDATE, 'N', 'N');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.24', 'South Korea', 'KR', 'Chuncheon', '42', 'Chuncheon', 'LGU+', SYSDATE, SYSDATE, 'N', 'Y');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.25', 'South Korea', 'KR', 'Gumi', '47', 'Gumi', 'KT', SYSDATE, SYSDATE, 'N', 'N');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.26', 'South Korea', 'KR', 'Namyangju', '41', 'Namyangju', 'SKB', SYSDATE, SYSDATE, 'Y', 'Y');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.27', 'South Korea', 'KR', 'Paju', '41', 'Paju', 'LGU+', SYSDATE, SYSDATE, 'N', 'N');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.28', 'South Korea', 'KR', 'Siheung', '41', 'Siheung', 'KT', SYSDATE, SYSDATE, 'N', 'Y');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.29', 'South Korea', 'KR', 'Anyang', '41', 'Anyang', 'SKB', SYSDATE, SYSDATE, 'N', 'N');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.30', 'South Korea', 'KR', 'Uijeongbu', '41', 'Uijeongbu', 'LGU+', SYSDATE, SYSDATE, 'N', 'Y');

  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.31', 'South Korea', 'KR', 'Hwaseong', '41', 'Hwaseong', 'KT', SYSDATE, SYSDATE, 'N', 'N');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.32', 'South Korea', 'KR', 'Gimpo', '41', 'Gimpo', 'SKB', SYSDATE, SYSDATE, 'Y', 'Y');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.33', 'South Korea', 'KR', 'Pyeongtaek', '41', 'Pyeongtaek', 'LGU+', SYSDATE, SYSDATE, 'N', 'N');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.34', 'South Korea', 'KR', 'Icheon', '41', 'Icheon', 'KT', SYSDATE, SYSDATE, 'N', 'Y');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.35', 'South Korea', 'KR', 'Gwangmyeong', '41', 'Gwangmyeong', 'SKB', SYSDATE, SYSDATE, 'N', 'N');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.36', 'South Korea', 'KR', 'Asan', '43', 'Asan', 'LGU+', SYSDATE, SYSDATE, 'N', 'Y');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.37', 'South Korea', 'KR', 'Osan', '41', 'Osan', 'KT', SYSDATE, SYSDATE, 'N', 'N');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.38', 'South Korea', 'KR', 'Yangsan', '48', 'Yangsan', 'SKB', SYSDATE, SYSDATE, 'N', 'Y');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.39', 'South Korea', 'KR', 'Geoje', '48', 'Geoje', 'LGU+', SYSDATE, SYSDATE, 'N', 'N');
  INSERT INTO JOIN_IP VALUES (JOIN_IP_SEQ.NEXTVAL, '203.0.113.40', 'South Korea', 'KR', 'Tongyeong', '48', 'Tongyeong', 'KT', SYSDATE, SYSDATE, 'N', 'Y');
END;

