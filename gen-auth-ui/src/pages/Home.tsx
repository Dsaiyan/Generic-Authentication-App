import { Link } from "react-router"

function Home() {
  return (
    <div className="min-h-svh flex flex-col items-center px-6 py-4 gap-14">

      {/* HERO SECTION */}
      <section className="max-w-5xl w-full text-center flex flex-col items-center gap-8">

        <div className="brutal-box brutal-lg brutal-surface px-10 py-12 flex flex-col gap-6">

          <h1 className="text-4xl md:text-6xl font-extrabold tracking-tight leading-tight">
            Secure. Modular. <br />
            Authentication <span className="underline underline-offset-8">Reimagined</span>
          </h1>

          <p className="text-base md:text-lg max-w-2xl mx-auto font-medium opacity-80">
            Gen-Auth is a standalone authentication system designed to integrate
            seamlessly with any application. Built for scalability, security,
            and developer flexibility.
          </p>
          
          {/* getting started section */}
          <div className="flex flex-col sm:flex-row gap-6 justify-center pt-4">
            <Link to="/signup">
              <button className="brutal-box brutal-sm brutal-press cursor-pointer bg-yellow-400 text-black font-bold h-10 px-6">
                Get Started
              </button>
            </Link>

            <Link to="/login">
              <button className="brutal-box brutal-sm brutal-press cursor-pointer bg-black text-white dark:bg-white dark:text-black font-bold h-10 px-6">
                Login
              </button>
            </Link>
          </div>

        </div>
      </section>

      {/* FEATURES SECTION */}
      <section className="max-w-6xl w-full grid md:grid-cols-3 gap-8">

        <div className="brutal-box brutal-surface p-8 flex flex-col gap-4">
          <h3 className="text-xl font-extrabold">Token-Based Security</h3>
          <p className="text-sm opacity-80">
            Secure JWT authentication with refresh strategy, role-based access,
            and hardened session management.
          </p>
        </div>

        <div className="brutal-box brutal-surface p-8 flex flex-col gap-4">
          <h3 className="text-xl font-extrabold">Plug & Play Integration</h3>
          <p className="text-sm opacity-80">
            Designed to work as a standalone service that integrates with any
            frontend or backend architecture.
          </p>
        </div>

        <div className="brutal-box brutal-surface p-8 flex flex-col gap-4">
          <h3 className="text-xl font-extrabold">Developer First</h3>
          <p className="text-sm opacity-80">
            Built using modern tooling with extensibility in mind. Clean APIs.
            Clear structure. Easy customization.
          </p>
        </div>

      </section>

      {/* FUTURE READY STRIP */}
      <section className="max-w-5xl w-full text-center">
        <div className="brutal-box brutal-surface px-10 py-10">
          <h2 className="text-2xl md:text-3xl font-extrabold">
            Future-Ready Authentication Infrastructure
          </h2>
          <p className="mt-4 text-sm md:text-base opacity-80">
            From email verification to password resets and OAuth expansion,
            Gen-Auth is structured to scale with your ecosystem.
          </p>
        </div>
      </section>

    </div>
  )
}

export default Home