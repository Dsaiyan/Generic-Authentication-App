import { useAuth } from "@/auth/UserAuth"
import { PageMotion } from "@/components/ui/animation/PageMotion"
import type User from "@/models/User"
import type UserUpdateFormData from "@/models/UserUpdateFormData"
import { userService } from "@/services/UserService"
import {
  CircleUser,
  Eye,
  EyeOff,
  Mail,
  User as UserIcon,
} from "lucide-react"
import { useEffect, useMemo, useState } from "react"

export default function Profile() {
  const { user, setUser } = useAuth()

  const [isEditing, setIsEditing] = useState(false)
  const [isPasswordEditing, setIsPasswordEditing] = useState(false)
  const [loading, setLoading] = useState(false)

  const [formData, setFormData] = useState({
    firstName: "",
    lastName: "",
    gender: "",
  })

  const [originalData, setOriginalData] = useState({
    firstName: "",
    lastName: "",
    gender: "",
  })

  const [passwordData, setPasswordData] = useState({
    password: "",
    confirmPassword: "",
  })

  const [showPassword, setShowPassword] = useState(false)
  const [showConfirm, setShowConfirm] = useState(false)

  /* ---------- SYNC USER ---------- */

  useEffect(() => {
    if (!user) return

    const snapshot = {
      firstName: user.firstName,
      lastName: user.lastName,
      gender: user.gender,
    }

    setFormData(snapshot)
    setOriginalData(snapshot)
  }, [user])

  const isDirty = useMemo(() => {
    return (
      formData.firstName !== originalData.firstName ||
      formData.lastName !== originalData.lastName ||
      formData.gender !== originalData.gender
    )
  }, [formData, originalData])

  const passwordValid =
    passwordData.password.length >= 6 &&
    passwordData.password === passwordData.confirmPassword

  const passwordDirty =
    (passwordData.password !== "" )||
    (passwordData.confirmPassword !== "")

  if (!user) return null

  const providerLabel = () => {
    switch (user.provider) {
      case "LOCAL":
        return "In-House"
      case "GOOGLE":
        return "Google Auth"
      case "GITHUB":
        return "GitHub Auth"
      default:
        return user.provider
    }
  }

  const isLocalUser = user.provider === "LOCAL"

  /* ---------- HANDLERS ---------- */

  const handleChange = (
    e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>
  ) => {
    setFormData((prev) => ({
      ...prev,
      [e.target.name]: e.target.value,
    }))
  }

  const handleUserUpdate = async () => {
    if (!isDirty) return

    try {
      setLoading(true)

      const payload: UserUpdateFormData = {
        id: user.id,
        email: user.email,
        password: "",
        profilePictureUrl: user.profilePictureUrl || "",
        firstName: formData.firstName,
        lastName: formData.lastName,
        gender: formData.gender,
      }

      const updatedUser: User = await userService.updateUserInfo(payload)

      setUser(updatedUser)
      setOriginalData({
        firstName: updatedUser.firstName,
        lastName: updatedUser.lastName,
        gender: updatedUser.gender,
      })

      setIsEditing(false)
    } finally {
      setLoading(false)
    }
  }

  const handlePasswordChange = (
    e: React.ChangeEvent<HTMLInputElement>
  ) => {
    setPasswordData((prev) => ({
      ...prev,
      [e.target.name]: e.target.value,
    }))
  }

  const handlePasswordUpdate = async () => {
    if (!passwordValid) return

    try {
      setLoading(true)

      const payload: UserUpdateFormData = {
        id: user.id,
        email: user.email,
        password: passwordData.password,
        profilePictureUrl: user.profilePictureUrl || "",
        firstName: user.firstName,
        lastName: user.lastName,
        gender: user.gender,
      }

      await userService.updateUserInfo(payload)

      setIsPasswordEditing(false)
      setPasswordData({ password: "", confirmPassword: "" })
    } finally {
      setLoading(false)
    }
  }

  /* ================= UI ================= */

  return (
    <PageMotion>
      <div className="flex justify-center px-6">
        <section className="max-w-4xl w-full">

          {/* OUTER CONTAINER */}
          <div className="rounded-2xl border-4 border-black bg-white p-10 shadow-[8px_8px_0px_#000]">

            <div className="flex flex-col md:flex-row gap-12">

              {/* LEFT PROFILE SECTION */}
              <div className="flex flex-col items-center gap-4 shrink-0">
                <img
                  src={user.profilePictureUrl || "/user_profile.png"}
                  alt="Profile"
                  className="w-32 h-32 rounded-full object-cover border-[3px] border-black"
                />
                <div className="text-xs font-bold uppercase tracking-wider border-2 border-black bg-white px-4 py-1 shadow-[6px_6px_0px_#000] transition-all duration-200 ease-out hover:shadow-[3px_3px_0px_#000] space-y-5">
                  {providerLabel()}
                </div>
              </div>

              {/* RIGHT DETAILS SECTION WITH BOUNCE SHADOW */}
              <div className="flex-1">

                <div className="group border-[3px] border-black p-6 bg-gray-50 shadow-[8px_8px_0px_#000] transition-all duration-200 ease-out hover:shadow-[3px_3px_0px_#000] space-y-5">

                  <EditableRow
                    icon={<UserIcon size={18} />}
                    label="First Name"
                    value={formData.firstName}
                    name="firstName"
                    isEditing={isEditing}
                    onChange={handleChange}
                  />

                  <EditableRow
                    icon={<UserIcon size={18} />}
                    label="Last Name"
                    value={formData.lastName}
                    name="lastName"
                    isEditing={isEditing}
                    onChange={handleChange}
                  />

                  <DetailRow
                    icon={<Mail size={18} />}
                    label="Email"
                    value={user.email}
                  />

                  <EditableRow
                    icon={<CircleUser size={18} />}
                    label="Gender"
                    value={formData.gender}
                    name="gender"
                    isEditing={isEditing}
                    onChange={handleChange}
                    isSelect
                  />
                </div>

                {/* PASSWORD SECTION */}
                {isPasswordEditing && (
                  <div className="mt-8 border-[3px] border-black p-6 bg-white shadow-[6px_6px_0px_#000] space-y-4">
                    <PasswordInput
                      label="New Password"
                      name="password"
                      value={passwordData.password}
                      show={showPassword}
                      toggle={() => setShowPassword((p) => !p)}
                      onChange={handlePasswordChange}
                    />
                    <PasswordInput
                      label="Confirm Password"
                      name="confirmPassword"
                      value={passwordData.confirmPassword}
                      show={showConfirm}
                      toggle={() => setShowConfirm((p) => !p)}
                      onChange={handlePasswordChange}
                    />
                    <div className="flex gap-4 mt-4">
                      <button
                        disabled={!passwordDirty || !passwordValid || loading}
                        onClick={handlePasswordUpdate}
                        className={`
                          brutal-box font-bold h-11 px-6 border-[3px] border-black
                          transition-all duration-150 ease-out
                          ${!passwordDirty || !passwordValid || loading
                            ? "bg-gray-300 text-gray-600 cursor-not-allowed shadow-[6px_6px_0px_#000]"
                            : "bg-green-500 text-black cursor-pointer shadow-[6px_6px_0px_#000] hover:shadow-[3px_3px_0px_#000] active:translate-x-3px active:translate-y-3px active:shadow-[0px_0px_0px_#000]"
                          }
                        `}
                      >
                        {loading ? "Updating..." : "Update Password"}
                      </button>
                      <button
                        onClick={() => {
                          setIsPasswordEditing(false)
                          setPasswordData({ password: "", confirmPassword: "" })
                        }}
                        className="brutal-box bg-grey-300 text-black font-bold h-11 px-6 
                                    border-[3px] border-black 
                                    shadow-[6px_6px_0px_#000] 
                                    transition-all duration-150 ease-out
                                    hover:shadow-[3px_3px_0px_#000]
                                    active:translate-x-3px active:translate-y-3px
                                    active:shadow-[0px_0px_0px_#000] cursor-pointer"
                      >
                        Cancel
                      </button>
                    </div>
                  </div>
                )}

                {/* ACTIONS */}
                {!isPasswordEditing && (
                  <div className="flex gap-4 mt-8">
                    {!isEditing ? (
                      <button
                        onClick={() => setIsEditing(true)}
                        className="brutal-box bg-yellow-400 text-black font-bold h-11 px-6 
                                    border-[3px] border-black 
                                    shadow-[6px_6px_0px_#000] 
                                    transition-all duration-150 ease-out
                                    hover:shadow-[3px_3px_0px_#000]
                                    active:translate-x-3px active:translate-y-3px
                                    active:shadow-[0px_0px_0px_#000] cursor-pointer"
                      >
                        Edit Profile
                      </button>
                    ) : (
                      <>
                        <button
                          disabled={!isEditing || !isDirty || loading}
                          onClick={handleUserUpdate}
                          className={`
                            brutal-box font-bold h-11 px-6 border-[3px] border-black
                            transition-all duration-150 ease-out
                            ${!isEditing || !isDirty || loading
                              ? "bg-gray-300 text-gray-600 cursor-not-allowed shadow-[6px_6px_0px_#000]"
                              : "bg-green-500 text-black cursor-pointer shadow-[6px_6px_0px_#000] hover:shadow-[3px_3px_0px_#000] active:translate-x-3px active:translate-y-3px active:shadow-[0px_0px_0px_#000]"
                            }
                          `}
                        >
                          {loading ? "Saving..." : "Save"}
                        </button>
                        <button
                          onClick={() => {
                            setIsEditing(false)
                            setFormData(originalData)
                          }}
                          className="brutal-box bg-grey text-black font-bold h-11 px-6 
                                      border-[3px] border-black 
                                      shadow-[6px_6px_0px_#000] 
                                      transition-all duration-150 ease-out
                                      hover:shadow-[3px_3px_0px_#000]
                                      active:translate-x-3px active:translate-y-3px
                                      active:shadow-[0px_0px_0px_#000] cursor-pointer"
                        >
                          Cancel
                        </button>
                      </>
                    )}

                    {isLocalUser && !isEditing && (
                      <button
                        onClick={() => setIsPasswordEditing(true)}
                        className="brutal-box bg-grey-300 text-black font-bold h-11 px-6 
                                    border-[3px] border-black 
                                    shadow-[6px_6px_0px_#000] 
                                    transition-all duration-150 ease-out
                                    hover:shadow-[3px_3px_0px_#000]
                                    active:translate-x-3px active:translate-y-3px
                                    active:shadow-[0px_0px_0px_#000] cursor-pointer"
                      >
                        Change Password
                      </button>
                    )}
                  </div>
                )}

              </div>
            </div>
          </div>
        </section>
      </div>
    </PageMotion>
  )
}

/* ---------- SUB COMPONENTS ---------- */

type EditableRowProps = {
  icon: React.ReactNode
  label: string
  value: string
  name: string
  isEditing: boolean
  onChange: (
    e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>
  ) => void
  isSelect?: boolean
}

const EditableRow = ({
  icon,
  label,
  value,
  name,
  isEditing,
  onChange,
  isSelect = false,
}: EditableRowProps) => (
  <div className="flex justify-between">
    <div className="flex items-center gap-3 font-semibold">
      {icon}
      <span>{label}</span>
    </div>
    {!isEditing ? (
      <span>{value}</span>
    ) : isSelect ? (
      <select
        name={name}
        value={value}
        onChange={onChange}
        className="border-2 border-black px-2 py-1"
      >
        <option value="">Select</option>
        <option value="Male">Male</option>
        <option value="Female">Female</option>
        <option value="Other">Other</option>
      </select>
    ) : (
      <input
        name={name}
        value={value}
        onChange={onChange}
        className="border-2 border-black px-2 py-1 text-right"
      />
    )}
  </div>
)

type DetailRowProps = {
  icon: React.ReactNode
  label: string
  value: string
}

const DetailRow = ({ icon, label, value }: DetailRowProps) => (
  <div className="flex justify-between">
    <div className="flex items-center gap-3 font-semibold">
      {icon}
      <span>{label}</span>
    </div>
    <span>{value}</span>
  </div>
)

type PasswordInputProps = {
  label: string
  name: string
  value: string
  show: boolean
  toggle: () => void
  onChange: (e: React.ChangeEvent<HTMLInputElement>) => void
}

const PasswordInput = ({
  label,
  name,
  value,
  show,
  toggle,
  onChange,
}: PasswordInputProps) => (
  <div className="flex flex-col gap-1">
    <label className="font-semibold">{label}</label>
    <div className="flex items-center border-2 border-black">
      <input
        type={show ? "text" : "password"}
        name={name}
        value={value}
        onChange={onChange}
        className="flex-1 px-3 py-2 outline-none"
      />
      <button type="button" onClick={toggle} className="px-3 cursor-pointer">
        {show ? <EyeOff size={18} /> : <Eye size={18} />}
      </button>
    </div>
  </div>
)