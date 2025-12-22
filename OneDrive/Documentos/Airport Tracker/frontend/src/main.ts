import './style.css'

async function fetchJson(url: string) {
  const res = await fetch(url);
  if (!res.ok) throw new Error(`${res.status} ${res.statusText}`);
  return res.json();
}

async function bootstrap() {
  const app = document.querySelector<HTMLDivElement>('#app')!;
  app.innerHTML = `<div style="font-family: system-ui; padding: 24px;">
    <h1>Airport Tracker Frontend</h1>
    <p>This simple UI fetches data from the Java backend.</p>
    <div id="health" style="background:#f5f5f5; padding:12px; margin-bottom:16px;">Loading health...</div>
    <h2>Airports</h2>
    <ul id="airports"></ul>
    <div id="error" style="color:red"></div>
  </div>`;

  try {
    const health = await fetchJson('http://localhost:8080/api/health');
    (document.getElementById('health') as HTMLDivElement).innerText = JSON.stringify(health, null, 2);

    const airports = await fetchJson('http://localhost:8080/api/airports');
    const ul = document.getElementById('airports') as HTMLUListElement;
    ul.innerHTML = airports.map((a: any) => `<li><strong>${a.iataCode}</strong> - ${a.name} (${a.city}, ${a.state ?? ''})</li>`).join('');
  } catch (e: any) {
    (document.getElementById('error') as HTMLDivElement).innerText = e.message;
  }
}

bootstrap();
