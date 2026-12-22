# Official Russian Trusted Root CA
The user explicitly approved trust of the verified **original** RSA CA only for the exact verified bank hostnames in Android's Network Security Configuration.

- Source: https://gu-st.ru/content/lending/russian_trusted_root_ca_pem.crt (public HTTPS, independently retrieved on authorized work computer; Sber official help references it: https://www.sberbank.ru/ru/person/kibrary/materialy-po-temam/sertifikaty-tls). References https://nuc.voskhod.ru/ and https://www.gosuslugi.ru/tls.
- DER length 1478 bytes; SHA256 D26D2D0231B7C39F92CC738512BA54103519E4405D68B5BD703E9788CA8ECF31.
- SPKI SHA256 02B8220C070728DB771D9AC59E54521C4EDDAD21A783BB26CFDF19C1DB0FAE37; subject and issuer Russian Trusted Root CA (The Ministry of Digital Development and Communications), serial 4096, sha256WithRSAEncryption, CA:TRUE pathlen:4; cert-sign/CRL-sign; valid until 2032-02-27 21:04:15 UTC. Self-signature validated using OpenSSL verify -check_ss_sig.
- No local/re-signed CA, intermediate-as-root, private key, user/device-added root store, installed system certificates, permissive TrustManager or SSL cancellation bypass. Android network trust added only for the exact verified hostnames listed in network_security_config.xml. Other origins use system roots only. Android's trust configuration is app-wide per hostname, not per WebView tab or process; this is not a dynamic switch. External/CustomTab browsers use their independent trust policy.
- Official developer API: https://developer.android.com/privacy-and-security/security-config ; https://developer.android.com/reference/android/webkit/WebViewClient.html .
- The browser still verifies hostname, validity and trust chain; a site that omits its intermediate certificate may fail. Actual bank connections have not been tested on an Android device. No claim of GOST TLS support.

## Verified address registry

| Bank | Canonical entrance | Primary identifying source |
|---|---|---|
| Альфа-Банк | https://web.alfabank.ru/ | https://alfabank.ru/cert/ |
| Т-Банк | https://www.tbank.ru/login/ | https://www.tbank.ru/bank/help/interfaces/online-banking/start/enter/ |
| МКБ | https://online.mkb.ru/ | https://mkb.ru/mobile |
| Точка | https://i.tochka.com/bank/ | https://tochka.com/knowledge/news/kak-zayti-v-lichnyy-kabinet-tochka-banka-esli-brauzer-vydayot-oshibku-vashe-podklyuchenie-ne-zashchishcheno/ |
| Райффайзен | https://online.raiffeisen.ru/ | https://www.raiffeisen.ru/disclaimer/ |
| Сбер | https://online.sberbank.ru/ | https://www.sberbank.ru/retail/ru/person/help/dist_services_faq/1602 |
| ВТБ | https://online.vtb.ru/ | https://www.vtb.ru/personal/online-servisy/vtb-online-web-login/ |
| Газпромбанк | https://ib.online.gpb.ru/ | https://www.gazprombank.ru/personal/page/online-bank/ |
| ПСБ | https://ib2.psbank.ru/ | https://www.psbank.ru/bank/faq |
| Россельхозбанк | https://online.rshb.ru/ | https://www.rshb.ru/natural/authorization-instructions |
| Совкомбанк | https://halvacard.ru/lk2 | https://sovcombank.ru/help/articles/person/bankovskie-karty/internet-banking-v-sovkombanke-polzuites-finansami-legko |
| Банк Санкт-Петербург | https://pwa.bspb.ru/ | https://www.bspb.ru/retail/ibank |
| Уралсиб | https://online.uralsib.ru/login | https://www.uralsib.ru/faq/personal/uralsib-onlayn/bezopasnost/osnovnye-pravila-finansovoy-bezopasnosti-pri-rabote-s-onlayn-bankom |
| Ак Барс | https://online.akbars.ru/ | https://online.akbars.ru/documents/AK%20BARS%20Online%20rules.pdf |
| ОТП Банк | https://online.otpbank.ru/ | https://www.otpbank.ru/online/security/ |
| Ренессанс | https://ib.rencredit.ru/#/login | https://rencredit.ru/loans/kreditniy-kalkulyator/ |
| Абсолют Банк | https://online.absolutbank.ru/ | https://absolutbank.ru/personal/online-servisy/absolyut-online/ |
| УБРиР | https://i.ubrr.ru/ | https://www.ubrr.ru/chastnym-klientam/servisy/rabotosposobnost-mobilnogo-prilozheniya-dlya-fizicheskih-lic-vosstanovlena |
| Синара | https://ib.sinara.ru/ | https://sinara.ru/chastnym-licam/install-app |
| WB Банк | https://online.wb-bank.ru/ | https://wb-bank.ru/uz/security |
| МТС Банк | https://personalbank.ru/ | https://www.mtsbank.ru/upload/content/chastnielica/distantservice/internetbanking/MTSBank_internetbank_security.pdf |
| Авангард | https://www.avangard.ru/rus/private/internetserv/ | https://www.avangard.ru/rus/private/internetserv/ |
| Банк ДОМ.РФ | https://my.domrfbank.ru/ | https://domrfbank.ru/upload/dbo_conditions_fl.pdf |
| Озон Банк | https://finance.ozon.ru/ | https://www.cbr.ru/finorg/foinfo/?id=2000000261279 |

The sources identify the public login/retail entrance; actual live TLS/login on Android has not been tested. DОМ.РФ current reachability not established, Ozon bank official public entrance may redirect to another authorization origin; unknown redirects fail closed and external browser remains available. Rosbank, Post Bank merged; Novikom and UniCredit not included pending current verification.

### Verified same-bank navigation aliases (0.1.38)
Public unauthenticated HTTPS only, authorized work computer, normal certifi system+verified RSA CA; no credentials or TLS bypass. Alfa entrance https://web.alfabank.ru/ returned 302 to https://private.auth.alfabank.ru, two further 302 on that exact host then HTTP 200. Bare https://tbank.ru/ redirected to https://www.tbank.ru; https://www.tbank.ru/login/ redirected on same host to 200. Only these two exact hostnames added to CA domain config and mapped to those two corresponding bank identities, never to other banks. No additional tile. Header displays actual verified origin.

Public checks from work network: 18/24 reached 200 after expected redirects; PSB local issuer certificate error, Avangard SSL error, MTS timeout, Halva 401, WB Bank 498, Ozon Bank 403 after same-host redirects. Public reachability is not an Android/login test.

### 0.1.39: RZD
User approved exact ticket.rzd.ru official RSA CA trust. Public HTTPS GET https://ticket.rzd.ru/main yielded 200 with mobile/desktop UA and verified root, no HTTP redirect. This is a regular Road category site, not a bank or a protected bank viewer. No wildcard/subdomains or speculative authentication host added.


## 0.1.46 scoped current bank issuer compatibility
User reported SSL_UNTRUSTED on Honor at exact private.auth.alfabank.ru and explicitly requested current official CA. The new official Russian Trusted Sub CA serial 1005 (2024-07-15 to 2029-07-19, 1772-byte DER), SHA256 2155785036c900dbb5f1bb2a1569c80c55595bd6bf94867a29bbddbc7d88a3f2, matches the public server wire intermediate and the leaf's signed AIA http://nuc-cdp.digital.gov.ru/cdp/subca_ssl_rsa2024.crt. Its signature was independently verified with the already verified official root (D26D2D…), CA:true pathlen0, critical keyCertSign/CRLSign. Root-only strict TLS validation of public endpoint succeeded outside Honor; Android compatibility remains unverified. This intermediate is explicitly added as an additional trust anchor ONLY for the existing 26 explicitly approved exact banking hosts, following user instruction to apply it to all bank entries; actual current issuer observed on Alfa/T/MKB, not asserted for all 26. No wildcard, ordinary hosts excluded. Android anchor semantics narrow chain issuer trust for that hostname but do not bypass hostname/leaf/validity checks; SSL error is still canceled, no proceed(). RZD remains exact system+root only; base system only. No private key or user re-signed certificate. 
