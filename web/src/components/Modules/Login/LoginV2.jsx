import {
  Box,
  Button,
  Checkbox,
  Flex,
  FormLabel,
  Heading,
  HStack,
  Image,
  Input,
  Link,
  VStack,
} from "@chakra-ui/react";
import { useNavigate } from "react-router-dom";

export default function Login() {
  return (
    <HStack h={"100vh"} w={"100vw"} gap={0}>
      <Box
        w={"40%"}
        h={"100%"}
        bgPos={"center"}
        bgSize={"cover"}
        bgImage="url('bg-login.jpg')"
      />
      <LoginFormUI />
    </HStack>
  );
}

function LoginFormUI() {
  const navigate = useNavigate()

  return (
    <VStack
      justify={"center"}
      align={"center"}
      w={"60%"}
      h={"100%"}
      bg={"red.500"}
      color={"white"}
    >
      <VStack w={"40%"}>
        <Image w={"17rem"} src="logo-sez.png" />

        {/* The HTML Login Form  */}
        <VStack w={"100%"} my={"3rem"} gap={"1.5rem"}>
          <Input w={"100%"} px={"1rem"} color={"black"} type="text" placeholder="Type here..." />
          <Input w={"100%"} px={"1rem"} color={"black"} type="text" placeholder="Type here..." />

          <HStack w={"100%"} justify={"space-between"}>
            <HStack align={"center"}>
              <Box border={"2px solid white"} padding={"0.3rem"} borderRadius={"0.2rem"} _hover={{"cursor": "pointer"}}/>
              <FormLabel>Recordar Usuario</FormLabel>
            </HStack>
            <Link href="#" textDecor={"underline"}>¿Problemas para inicar sesión?</Link>
          </HStack>

          <Button
            w={"100%"}
            py={"0.9rem"}
            fontWeight={"bold"}
            fontSize={"lg"}
            borderRadius={"1rem"}
            bg={"red.400"}
            onClick={()=> navigate("/dashboard")}
          >
            INICIAR SESIÓN
          </Button>
        </VStack>
      </VStack>

      <Image w={"12rem"} src="logo-2021-2027.png"/>
    </VStack>
  );
}