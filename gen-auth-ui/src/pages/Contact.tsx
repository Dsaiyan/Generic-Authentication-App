import { useState, type ChangeEvent } from "react"

interface ContactFormData {
  name: string
  email: string
  message: string
}

function Contact() {
  const [formData, setFormData] = useState<ContactFormData>({
    name: "",
    email: "",
    message: ""
  })

  const handleChange = (
    e: ChangeEvent<HTMLInputElement | HTMLTextAreaElement>
  ) => {
    const { name, value } = e.target

    setFormData((prev) => ({
      ...prev,
      [name as keyof ContactFormData]: value
    }))
  }

  const handleSubmit = (
    e: React.FormEvent<HTMLFormElement>
  ) => {
    e.preventDefault()
    console.log("Contact form submitted:", formData)
    // TODO: integrate backend contact endpoint later
  }

  return (
    <div className="min-h-svh flex flex-col items-center px-6 py-4 gap-14">

      {/* HERO */}
      <section className="max-w-5xl w-full text-center flex flex-col items-center gap-8">
        <div className="brutal-box brutal-lg brutal-surface px-10 py-12 flex flex-col gap-6">
          <h1 className="text-4xl md:text-5xl font-extrabold">
            Contact Gen-Auth
          </h1>
          <p className="text-base md:text-lg opacity-80 max-w-2xl mx-auto">
            Whether you're integrating, contributing, or reporting a security
            issue — we're here to help.
          </p>
        </div>
      </section>

      {/* CONTACT GRID */}
      <section className="max-w-6xl w-full grid md:grid-cols-2 gap-8">

        {/* LEFT: CONTACT DETAILS */}
        <div className="brutal-box brutal-surface p-10 flex flex-col gap-8">

          <div className="flex flex-col gap-2">
            <h3 className="text-xl font-extrabold">General Inquiries</h3>
            <p className="opacity-80">contact@gen-auth.io</p>
          </div>

          <div className="flex flex-col gap-2">
            <h3 className="text-xl font-extrabold">Technical Support</h3>
            <p className="opacity-80">support@gen-auth.io</p>
          </div>

          <div className="flex flex-col gap-2">
            <h3 className="text-xl font-extrabold">Security Reports</h3>
            <p className="opacity-80">security@gen-auth.io</p>
          </div>

          <div className="flex flex-col gap-2">
            <h3 className="text-xl font-extrabold">Office</h3>
            <p className="opacity-80">
              Gen-Auth Labs <br />
              42 Modular Systems Avenue <br />
              Bangalore, India 560001
            </p>
          </div>

          <div className="pt-4">
            <a
              href="https://github.com/gen-auth/gen-auth-engine"
              target="_blank"
              rel="noopener noreferrer"
            >
              <button
                type="button"
                className="brutal-box brutal-sm brutal-press cursor-pointer bg-black text-white dark:bg-white dark:text-black font-bold h-11 px-6"
              >
                View Open Source Repository
              </button>
            </a>
          </div>

        </div>

        {/* RIGHT: CONTACT FORM */}
        <div className="brutal-box brutal-surface p-10 flex flex-col gap-8">

          <h2 className="text-2xl font-extrabold">
            Send a Message
          </h2>

          <form onSubmit={handleSubmit} className="flex flex-col gap-6">

            {/* Name */}
            <div className="flex flex-col gap-2">
              <label className="font-bold text-sm">Name</label>
              <input
                type="text"
                name="name"
                required
                placeholder="John Doe"
                value={formData.name}
                onChange={handleChange}
                className="brutal-box brutal-sm px-4 py-3 w-full focus:outline-none"
              />
            </div>

            {/* Email */}
            <div className="flex flex-col gap-2">
              <label className="font-bold text-sm">Email</label>
              <input
                type="email"
                name="email"
                required
                placeholder="john.doe@example.com"
                value={formData.email}
                onChange={handleChange}
                className="brutal-box brutal-sm px-4 py-3 w-full focus:outline-none"
              />
            </div>

            {/* Message */}
            <div className="flex flex-col gap-2">
              <label className="font-bold text-sm">Message</label>
              <textarea
                name="message"
                rows={5}
                required
                placeholder="Describe your inquiry or issue..."
                value={formData.message}
                onChange={handleChange}
                className="brutal-box brutal-sm px-4 py-3 w-full resize-none focus:outline-none"
              />
            </div>

            <button
              type="submit"
              className="brutal-box brutal-sm brutal-press cursor-pointer bg-yellow-400 text-black font-bold h-11"
            >
              Send Message
            </button>

          </form>

        </div>

      </section>

    </div>
  )
}

export default Contact