function About() {
  return (
    <div className="min-h-svh flex flex-col items-center px-6 py-4 gap-14">

      {/* HERO */}
      <section className="max-w-5xl w-full text-center flex flex-col items-center gap-8">
        <div className="brutal-box brutal-lg brutal-surface px-10 py-12 flex flex-col gap-6">
          <h1 className="text-4xl md:text-5xl font-extrabold leading-tight">
            About Gen-Auth
          </h1>
          <p className="text-base md:text-lg max-w-3xl mx-auto font-medium opacity-80">
            A high-performance, cloud-native authentication microservice
            engineered for seamless integration across modern ecosystems.
            Built with Java 25 and Spring Boot 4+, designed to scale without
            compromise.
          </p>
        </div>
      </section>

      {/* CORE ARCHITECTURE */}
      <section className="max-w-6xl w-full flex flex-col gap-8">

        <div className="brutal-box brutal-surface p-10 flex flex-col gap-6">
          <h2 className="text-2xl font-extrabold">
            Core Architectural Pillars
          </h2>

          <div className="flex flex-col gap-6 text-sm md:text-base">

            <div>
              <h3 className="font-extrabold">Dual-Token Security Model</h3>
              <p className="opacity-80 mt-2">
                A hybrid strategy balancing stateless scalability with
                centralized session control.
              </p>
              <ul className="list-disc pl-6 mt-2 opacity-80 space-y-1">
                <li>
                  <span className="font-bold">JWT Access Tokens:</span> Short-lived,
                  self-contained tokens for high-speed, decentralized API authorization.
                </li>
                <li>
                  <span className="font-bold">Opaque Refresh Tokens:</span> Long-lived,
                  server-side references enabling immediate session revocation
                  and security auditing.
                </li>
              </ul>
            </div>

            <div>
              <h3 className="font-extrabold">OAuth2 Gold Standard</h3>
              <p className="opacity-80 mt-2">
                Implements the Authorization Code Flow for Google and GitHub.
                Credentials never touch the frontend. Secure token exchanges
                occur exclusively via protected backend channels.
              </p>
            </div>

            <div>
              <h3 className="font-extrabold">Built for Java 25 & Spring Boot 4+</h3>
              <p className="opacity-80 mt-2">
                Optimized for the latest JVM advancements including enhanced
                Virtual Threads for high-concurrency authentication workloads,
                and Spring Framework 6+ baseline for first-class Native Image
                support.
              </p>
            </div>

          </div>
        </div>

      </section>

      {/* TECHNICAL FEATURES GRID */}
      <section className="max-w-6xl w-full grid md:grid-cols-2 gap-8">

        <div className="brutal-box brutal-surface p-8 flex flex-col gap-4">
          <h3 className="text-xl font-extrabold">Pluggable Identity Providers</h3>
          <p className="text-sm opacity-80">
            Seamless support for Google and GitHub social logins alongside
            traditional Email/Password authentication.
          </p>
        </div>

        <div className="brutal-box brutal-surface p-8 flex flex-col gap-4">
          <h3 className="text-xl font-extrabold">Zero-Knowledge Backend</h3>
          <p className="text-sm opacity-80">
            All OAuth credentials, signing keys, and integration secrets are
            injected via environment variables. No hardcoded configuration.
            Fully portable. Fully pluggable.
          </p>
        </div>

        <div className="brutal-box brutal-surface p-8 flex flex-col gap-4">
          <h3 className="text-xl font-extrabold">Extendable Security Chain</h3>
          <p className="text-sm opacity-80">
            Modular Security Filter Chain architecture allows injection of
            custom roles, permissions, or MFA logic without rewriting core
            components.
          </p>
        </div>

        <div className="brutal-box brutal-surface p-8 flex flex-col gap-4">
          <h3 className="text-xl font-extrabold">Clean Architecture</h3>
          <p className="text-sm opacity-80">
            Strict separation between Controller, Identity Service, and Token
            Management layers. Built on SOLID principles for maintainability
            and long-term scalability.
          </p>
        </div>

      </section>

      {/* INTEGRATION GUIDE */}
      <section className="max-w-5xl w-full">
        <div className="brutal-box brutal-surface px-10 py-10 flex flex-col gap-6">
          <h2 className="text-2xl font-extrabold">Integration Guide</h2>
          <p className="text-sm md:text-base opacity-80">
            To integrate Gen-Auth into your ecosystem, configure required
            environment variables such as CLIENT_ID, CLIENT_SECRET,
            JWT_SECRET, and provider credentials. Deployment manifests and
            configuration maps are available in the open-source repository.
          </p>
        </div>
      </section>

      {/* VISION */}
      <section className="max-w-5xl w-full text-center">
        <div className="brutal-box brutal-surface px-10 py-12 flex flex-col gap-6">
          <h2 className="text-2xl md:text-3xl font-extrabold">
            The Vision
          </h2>
          <p className="text-sm md:text-base opacity-80 max-w-3xl mx-auto">
            This is not a login script. It is a pluggable identity engine.
            Engineered for developers who demand production-grade
            authentication without technical debt. Drop it in. Configure your
            providers. Deploy with confidence.
          </p>
        </div>
      </section>

    </div>
  )
}

export default About