# Bai 3: Tich Hop Log Tracing Tap Trung SLF4J MDC voi OpenTelemetry TraceId

## 1. Phan tich: Co che ThreadLocal cua MDC va rui ro ro ri

SLF4J MDC (Mapped Diagnostic Context) su dung co che `ThreadLocal` de luu tru du lieu.
`ThreadLocal` dam bao moi Thread co mot ban sao Map rieng biet, cac Thread khac khong the doc du lieu cua nhau.

Rui ro trong Thread Pool (Tomcat):
- Tomcat khong tao Thread moi cho tung request. No tai su dung Thread tu mot pool co san (~200 thread mac dinh).
- Neu `MDC.clear()` khong duoc goi sau khi request ket thuc, ThreadLocal se con luu lai `trace_id` cu.
- Request tiep theo duoc Tomcat phan phoi vao cung Thread do se ke thua `trace_id` sai -> Log bi nhiem cheo, rat kho debug.
- Tu do nen phai dung `try-finally` trong `TraceMdcFilter` de dam bao `MDC.clear()` LUON chay, ke ca khi co Exception.

## 2. Console Log chung minh trace_id dong nhat

```
// Mot request: POST /api/v1/banking/process

2026-08-25 18:55:00.100 [http-nio-8080-exec-1] DEBUG [4bf92f3577b34da6a3ce929d0e0e4736] c.r.filter.TraceMdcFilter      - MDC trace_id da duoc nap: 4bf92f3577b34da6a3ce929d0e0e4736
2026-08-25 18:55:00.110 [http-nio-8080-exec-1] INFO  [4bf92f3577b34da6a3ce929d0e0e4736] c.r.controller.AgentController - Nhan request chuyen khoan tu USR_999
2026-08-25 18:55:00.150 [http-nio-8080-exec-1] INFO  [4bf92f3577b34da6a3ce929d0e0e4736] c.r.service.BankingAgentService - Goi Primary Cloud LLM...
2026-08-25 18:55:01.800 [http-nio-8080-exec-1] INFO  [4bf92f3577b34da6a3ce929d0e0e4736] c.r.service.BankingAgentService - LLM tra ket qua thanh cong sau 1650ms
```

Tat ca 4 dong log tu Filter -> Controller -> Service deu co cung `trace_id = 4bf92f3...`
