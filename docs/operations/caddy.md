# Caddy 운영

웹서버는 호스트에 설치한 Caddy를 사용하고 systemd로 관리합니다.
Cloudflare는 DNS only이며 브라우저가 Caddy에 직접 접속합니다.
인증서는 Caddy가 Let's Encrypt에서 발급하고 자동 갱신합니다.
Caddyfile은 CD가 업로드한 뒤 서버에서 검사하고 reload합니다.

설계와 성능 비교 기준은 [인프라 결정](../decisions/infra.md)에 있습니다.

## 설치

[공식 Ubuntu 설치 안내](https://caddyserver.com/docs/install#debian-ubuntu-raspbian)에 따라 Caddy를 설치합니다.
ACL 도구는 `sudo apt-get install acl`로 설치합니다.
DNS의 두 서비스 레코드는 실제 서버를 가리키도록 설정합니다.

첫 CD 실행 전에 기준 Caddyfile을 `~/gakkaweo/caddy/Caddyfile`에 업로드하고
아래 파일 연결과 권한, 서비스 환경 변수를 한 번 설정합니다.

## 파일 경로와 권한

기존 프론트엔드 배포 대상 `~/gakkaweo/frontend/dist`와 업로드 경로를 유지합니다.
배포 계정으로 접속한 셸에서 실제 경로를 확인하고 Caddy에 읽기 권한만 부여합니다.
`dist`를 재생성해도 권한이 이어지도록 부모 디렉터리에 기본 ACL을 둡니다.

```bash
app_dir="$HOME/gakkaweo"
mkdir -p "$app_dir/caddy"
sudo ln -sfn "$app_dir/caddy/Caddyfile" /etc/caddy/Caddyfile
sudo setfacl -m u:caddy:--x "$(dirname "$app_dir")" "$app_dir"
sudo setfacl -R -m u:caddy:r-X "$app_dir/frontend" "$app_dir/uploads" "$app_dir/caddy"
sudo find "$app_dir/frontend" "$app_dir/uploads" "$app_dir/caddy" -type d -exec setfacl -m d:u:caddy:rx {} +
```

`sudo systemctl edit caddy`에서 아래 경로를 실제 배포 계정 경로로 지정합니다.
기존 unit 전체를 복사하지 않고 변경할 항목만 추가합니다.

```ini
[Service]
Environment="FRONTEND_ROOT=/home/<배포계정>/gakkaweo/frontend/dist"
Environment="UPLOADS_ROOT=/home/<배포계정>/gakkaweo/uploads"
ProtectHome=read-only
```

```bash
sudo systemctl daemon-reload
sudo -u caddy env FRONTEND_ROOT="$app_dir/frontend/dist" UPLOADS_ROOT="$app_dir/uploads" \
  caddy validate --config /etc/caddy/Caddyfile
sudo -u caddy test -r "$app_dir/frontend/dist/index.html"
sudo systemctl enable --now caddy
```

인증서 저장소의 실제 위치와 소유자는 설치한 서비스 기준으로 확인합니다.
해당 디렉터리를 지우거나 권한을 넓히지 않습니다. 일반 제품 배포에서는 건드리지 않습니다.
공개 root 안에 symlink, 환경 변수 파일, 인증서 키를 두지 않습니다.

## 서비스 관리

HTTP/HTTPS에는 TCP 80/443, HTTP/3에는 UDP 443을 사용합니다.
관리 API 2019는 loopback에만 둡니다. 접속 IP는 Caddy의 직접 연결 주소를 사용합니다.

```bash
sudo systemctl status caddy --no-pager
sudo journalctl -u caddy --since '10 minutes ago' --no-pager
```

## 설정 자동 배포

프론트엔드는 기존 CD로 dist를 교체하고 백엔드/AI는 기존 Docker CD로 배포합니다.
주소와 포트가 같으면 Caddy 재시작이나 설정 배포는 필요하지 않습니다.
Caddyfile은 main 반영 시 자동 배포합니다. 수동 CD의 `caddy` 입력으로 같은 작업을 실행할 수도 있습니다.
CD는 기존 SSH 설정을 재사용하며 파일 업로드 후 아래 명령을 실행합니다.

```bash
export FRONTEND_ROOT="$HOME/gakkaweo/frontend/dist"
export UPLOADS_ROOT="$HOME/gakkaweo/uploads"
caddy validate --config /etc/caddy/Caddyfile && caddy reload --config /etc/caddy/Caddyfile
```

설정 검사가 실패하면 reload하지 않고 배포도 실패로 처리합니다.
reload는 loopback 관리 API를 사용하므로 배포 계정에 추가 sudo 권한을 부여하지 않습니다.
서버 설정은 저장소 파일로 관리하고 패키지 업데이트는 별도 점검 때 버전과 재시작 결과를 확인합니다.

## SSH와 앱 배포 점검

2026-12-13 cloud-init에서 허용하던 비밀번호 인증을 `/etc/ssh/sshd_config.d/00-local-security.conf`에서 차단했습니다.
파일은 root 소유, 0644 권한입니다. root 로그인 금지, 인증 시도 3회와 기존 Fail2ban/방화벽은 유지합니다.

| 설정 | 적용 전 | 적용 후 |
| --- | --- | --- |
| PasswordAuthentication | yes | no |
| LoginGraceTime | 120초 | 20초 |
| PerSourceMaxStartups | 제한 없음 | IP별 미인증 연결 3개 |

설정 변경 시 `sudo sshd -t`/`sudo sshd -T` 검사 후 `sudo systemctl reload ssh`를 실행합니다.
기존 접속은 새 키 접속을 확인한 뒤 종료합니다. 이번 적용 후 새 키 접속은 5회 연속 성공했습니다.

앱 배포 전후에는 DB/Redis의 컨테이너 ID, `StartedAt`, `RestartCount`와 최근 정기 백업 성공을 확인합니다.
AI는 모델 준비 health와 실제 유사도 응답도 확인합니다.

2026-12-13 [자동 배포](https://github.com/RabeMaster/gakkaweo/actions/runs/49116327712) 후 로그인 유지, 오늘 문제, 랭킹, SSE와 익명 추측 응답을 확인했습니다.
DB/Redis의 컨테이너 ID, 시작 시각과 재시작 횟수는 배포 전과 같았습니다.

## 측정과 백업 점검 기록

성능을 비교할 때는 같은 외부 회선에서 HTML/health/오늘 문제 API를 새 연결로 각각 7회,
JS를 5회 측정합니다. 연결 재사용과 브라우저 첫 방문/재방문은 따로 비교합니다.
TTFB, 전체 수신 시간, 전송 크기와 압축 해제 본문 해시를 인프라 문서에 추가합니다.
측정 원본과 일회성 도구는 로컬 증거로 보관하며 저장소에 넣지 않습니다.

2026-12-13 호스트 Caddy 2.11.9의 systemd 실행과 자동 시작을 확인했습니다.
두 서비스 A 레코드를 DNS only로 저장했고 Let's Encrypt 공개 인증서 검증과 HTTPS 200을 확인했습니다.
SSE는 압축 없이 랭킹과 heartbeat를 수신했으며 브라우저에서도 오늘 문제와 실시간 랭킹을 확인했습니다.
03:43 KST의 직접 연결 측정 결과는 인프라 문서에 기록했습니다.

2026-12-13 02:12 KST에 최신 R2 백업 `gakkaweo_20261212_040002.tar.gz`를
네트워크가 차단된 임시 PostgreSQL 16에 복원했습니다. 4.68초/종료 코드 0으로
해시, 세 테이블 행 개수와 이미지 참조 검사를 통과했습니다.
운영 PostgreSQL의 시작 시각/재시작 횟수는 같았고 임시 컨테이너와 볼륨도 정리됐습니다.
정기 감시 신호와 Discord 메시지는 추가로 보내지 않았습니다.

운영 `backup.sh`, `restore-test.sh`, `lib.sh`는 Git보다 이전 버전입니다.
tar 오류 처리, 업로드 생략 시 감시 신호, 빈 환경 변수 처리와 복원 사전 검사 등에 차이가 있습니다.
이 차이는 백업 스크립트의 별도 정리 항목입니다.
백업의 기존 구성과 예약은 [백업 운영 문서](../../infra/backup/README.md)를 따릅니다.
