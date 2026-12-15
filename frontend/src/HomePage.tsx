import './HomePage.css'
import { Icon } from './Icons'

// DS-cas-home. No bulletin has been imported yet and the API has no locality route, so the
// screen shows its "no bulletins yet" state; the map has no sampling points to draw.
export function HomePage() {
  return (
    <>
      <form className="search" role="search" onSubmit={(event) => event.preventDefault()}>
        <label htmlFor="q">Strada sau localitatea ta</label>
        <div className="search-box">
          <Icon name="search" size={24} />
          <input id="q" type="search" placeholder="de ex. Str. Țiglari sau Cisnădie" autoComplete="off" />
        </div>
      </form>

      <div className="layout">
        <section className="map" aria-label="Hartă: puncte de prelevare colorate după status">
          <svg className="map-art" viewBox="0 0 400 300" preserveAspectRatio="none" aria-hidden="true">
            <path d="M0 210 C80 190 140 230 220 200 S340 150 400 170" fill="none" stroke="currentColor" strokeWidth="10" />
            <path d="M120 0 C130 80 110 160 150 300" fill="none" stroke="currentColor" strokeWidth="6" />
            <path d="M0 90 C100 110 250 70 400 100" fill="none" stroke="currentColor" strokeWidth="6" />
            <path d="M280 0 C270 100 300 200 260 300" fill="none" stroke="currentColor" strokeWidth="4" />
          </svg>
        </section>

        <section className="results" aria-labelledby="results-title">
          <div className="results-head">
            <h2 id="results-title">Străzi și localități</h2>
          </div>

          <div className="empty">
            <h2>Încă nu avem buletine</h2>
            <p>Localitățile apar aici după primul import din monitorizarea operațională a Apă-Canal Sibiu.</p>
          </div>

          <section className="legend" aria-labelledby="legend-title">
            <h2 id="legend-title">Ce înseamnă statusurile</h2>
            <dl>
              <div>
                <dt>
                  <span className="chip chip-bun">
                    <Icon name="bun" size={16} />
                    Bun
                  </span>
                </dt>
                <dd>Ultimul buletin e recent și se încadrează în valorile limită.</dd>
              </div>
              <div>
                <dt>
                  <span className="chip chip-date-vechi">
                    <Icon name="date-vechi" size={16} />
                    Date vechi
                  </span>
                </dt>
                <dd>Ultimul buletin e mai vechi decât pragul de vechime. Nu înseamnă „bun”.</dd>
              </div>
              <div>
                <dt>
                  <span className="chip chip-depasire">
                    <Icon name="depasire" size={16} />
                    Depășire
                  </span>
                </dt>
                <dd>Un buletin are o valoare în afara valorii limită a parametrului ei.</dd>
              </div>
            </dl>
          </section>
        </section>
      </div>
    </>
  )
}
